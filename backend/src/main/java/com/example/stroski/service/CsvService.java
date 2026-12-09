package com.example.stroski.service;

import com.example.stroski.model.Kategorija;
import com.example.stroski.model.Strosek;
import com.example.stroski.model.Uporabnik;
import com.example.stroski.repository.KategorijaRepository;
import com.example.stroski.repository.StrosekRepository;
import com.example.stroski.repository.UporabnikRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class CsvService {

    /** Rezultat uvoza: koliko vrstic je bilo shranjenih in zakaj so bile ostale zavrnjene. */
    public record UvozPorocilo(int uvozenih, int zavrnjenih, List<String> napake) {}

    private static final String[] GLAVA = {"naziv", "znesek", "kategorija", "datum"};
    private static final int MAX_VRSTIC = 5000;
    private static final int MAX_NAPAK_V_POROCILU = 50;
    private static final int MAX_DOLZINA_NAZIVA = 255;
    private static final double MAX_ZNESEK = 1_000_000_000d;
    private static final Charset WINDOWS_1250 = Charset.forName("windows-1250");

    private final StrosekRepository strosekRepository;
    private final KategorijaRepository kategorijaRepository;
    private final UporabnikRepository uporabnikRepository;

    public CsvService(StrosekRepository strosekRepository,
                      KategorijaRepository kategorijaRepository,
                      UporabnikRepository uporabnikRepository) {
        this.strosekRepository = strosekRepository;
        this.kategorijaRepository = kategorijaRepository;
        this.uporabnikRepository = uporabnikRepository;
    }

    // ------------------------------------------------------------------ IZVOZ

    /**
     * Zapiše stroške v CSV: ločilo ';', decimalna vejica, UTF-8 z BOM,
     * da se datoteka v slovenskem Excelu odpre pravilno (šumniki, številke).
     */
    public void izvozi(List<Strosek> stroski, Writer out) throws IOException {
        out.write('\uFEFF');
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setRecordSeparator("\r\n")
                .setHeader(GLAVA)
                .build();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            for (Strosek s : stroski) {
                printer.printRecord(
                        zavaruj(s.getNaziv()),
                        s.getZnesek() == null ? "" : String.format(Locale.GERMANY, "%.2f", s.getZnesek()),
                        s.getKategorija() == null ? "" : zavaruj(s.getKategorija().getNaziv()),
                        s.getDatum() == null ? "" : s.getDatum().toString());
            }
            printer.flush();
        }
    }

    /** Zaščita pred CSV/formula injection: celice, ki bi jih Excel razumel kot formulo, dobijo predpono '. */
    private static String zavaruj(String vrednost) {
        if (vrednost == null || vrednost.isEmpty()) {
            return "";
        }
        if (jeZacetekFormule(vrednost.charAt(0))) {
            return "'" + vrednost;
        }
        return vrednost;
    }

    /** Znaki, s katerimi se začne celica, ki bi jo Excel razumel kot formulo. */
    private static boolean jeZacetekFormule(char c) {
        return c == '=' || c == '+' || c == '-' || c == '@' || c == '\t' || c == '\r';
    }

    /** Obratna operacija od {@link #zavaruj}: odstrani predpono ', ki jo je dodal izvoz, da je izvoz+uvoz brez izgube. */
    static String odzavaruj(String vrednost) {
        if (vrednost.length() > 1 && vrednost.charAt(0) == '\'' && jeZacetekFormule(vrednost.charAt(1))) {
            return vrednost.substring(1);
        }
        return vrednost;
    }

    // ------------------------------------------------------------------ UVOZ

    /**
     * Prebere CSV s stolpci naziv, znesek, kategorija, datum. Veljavne vrstice shrani,
     * neveljavne preskoči in jih opiše v poročilu. Vsak uvožen strošek pripada podanemu uporabniku.
     *
     * @throws IllegalArgumentException če uporabnik ne obstaja ali datoteka nima pričakovane oblike
     *                                  (v tem primeru se ne shrani nič)
     */
    @Transactional
    public UvozPorocilo uvozi(InputStream in, Long uporabnikId) throws IOException {
        if (uporabnikId == null) {
            throw new IllegalArgumentException("Manjka ID uporabnika.");
        }
        Uporabnik uporabnik = uporabnikRepository.findById(uporabnikId)
                .orElseThrow(() -> new IllegalArgumentException("Uporabnik z ID " + uporabnikId + " ne obstaja."));

        String besedilo = preberiBesedilo(in);
        if (besedilo.isBlank()) {
            throw new IllegalArgumentException("Datoteka je prazna.");
        }

        String prvaVrstica = besedilo.lines().findFirst().orElse("");
        char locilo = prvaVrstica.contains(";") ? ';' : ',';

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(locilo)
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        Map<String, Kategorija> kategorije = new HashMap<>();
        for (Kategorija k : kategorijaRepository.findAll()) {
            kategorije.put(k.getNaziv().trim().toLowerCase(Locale.ROOT), k);
        }

        List<Strosek> veljavni = new ArrayList<>();
        List<String> napake = new ArrayList<>();
        int zavrnjenih = 0;
        int zaporedna = 0;

        try (CSVParser parser = format.parse(new StringReader(besedilo))) {
            Set<String> stolpciVDatoteki = new HashSet<>();
            for (String ime : parser.getHeaderNames()) {
                stolpciVDatoteki.add(ime == null ? "" : ime.trim().toLowerCase(Locale.ROOT));
            }
            for (String stolpec : GLAVA) {
                if (!stolpciVDatoteki.contains(stolpec)) {
                    throw new IllegalArgumentException(
                            "Manjka stolpec '" + stolpec + "'. Pričakovana glava: naziv;znesek;kategorija;datum");
                }
            }

            for (CSVRecord zapis : parser) {
                zaporedna++;
                if (zaporedna > MAX_VRSTIC) {
                    throw new IllegalArgumentException("Datoteka ima preveč vrstic (največ " + MAX_VRSTIC + ").");
                }
                String napaka = null;
                Strosek strosek = null;
                try {
                    strosek = preberiVrstico(zapis, kategorije, uporabnik);
                } catch (IllegalArgumentException e) {
                    napaka = e.getMessage();
                }
                if (strosek != null) {
                    veljavni.add(strosek);
                } else {
                    zavrnjenih++;
                    if (napake.size() < MAX_NAPAK_V_POROCILU) {
                        napake.add("Vrstica " + zaporedna + ": " + napaka);
                    }
                }
            }
        }

        strosekRepository.saveAll(veljavni);
        return new UvozPorocilo(veljavni.size(), zavrnjenih, napake);
    }

    private Strosek preberiVrstico(CSVRecord zapis, Map<String, Kategorija> kategorije, Uporabnik uporabnik) {
        if (!zapis.isConsistent()) {
            throw new IllegalArgumentException("število stolpcev se ne ujema z glavo.");
        }

        String naziv = odzavaruj(zapis.get("naziv"));
        if (naziv.isBlank()) {
            throw new IllegalArgumentException("naziv je prazen.");
        }
        if (naziv.length() > MAX_DOLZINA_NAZIVA) {
            throw new IllegalArgumentException("naziv je predolg (največ " + MAX_DOLZINA_NAZIVA + " znakov).");
        }

        double znesek = parsirajZnesek(zapis.get("znesek"));

        String imeKategorije = zapis.get("kategorija").trim();
        Kategorija kategorija = kategorije.get(imeKategorije.toLowerCase(Locale.ROOT));
        if (kategorija == null) {
            throw new IllegalArgumentException("kategorija '" + imeKategorije + "' ne obstaja.");
        }

        LocalDate datum = parsirajDatum(zapis.get("datum"));

        Strosek strosek = new Strosek(naziv.trim(), znesek, kategorija, datum);
        strosek.setUporabnik(uporabnik);
        return strosek;
    }

    /** Sprejme 12.50, 12,50 in 1.234,50. */
    static double parsirajZnesek(String surov) {
        String s = surov.replace(" ", "").replace("\u00A0", "");
        if (s.isEmpty()) {
            throw new IllegalArgumentException("znesek je prazen.");
        }
        if (s.contains(",") && s.contains(".")) {
            s = s.replace(".", "").replace(",", ".");
        } else {
            s = s.replace(",", ".");
        }
        double vrednost;
        try {
            vrednost = Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("znesek '" + surov + "' ni veljavno število.");
        }
        if (Double.isNaN(vrednost) || Double.isInfinite(vrednost) || vrednost <= 0 || vrednost > MAX_ZNESEK) {
            throw new IllegalArgumentException("znesek mora biti pozitiven in manjši od 1.000.000.000.");
        }
        return Math.round(vrednost * 100.0) / 100.0;
    }

    /** Sprejme 2026-12-01 in 1.12.2026 / 01.12.2026. */
    static LocalDate parsirajDatum(String surov) {
        String s = surov.trim();
        // STRICT: 31.2.2026 mora biti zavrnjen in se ne sme tiho spremeniti v 28.2.2026
        List<DateTimeFormatter> formati = List.of(
                DateTimeFormatter.ISO_LOCAL_DATE,
                DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT));
        for (DateTimeFormatter f : formati) {
            try {
                return LocalDate.parse(s, f);
            } catch (DateTimeParseException ignored) {
                // poskusi naslednji format
            }
        }
        throw new IllegalArgumentException("datum '" + surov + "' ni veljaven (uporabi LLLL-MM-DD ali D.M.LLLL).");
    }

    /** UTF-8; če vsebuje neveljavne znake (Excel »CSV« v slovenščini), poskusi windows-1250. */
    private static String preberiBesedilo(InputStream in) throws IOException {
        byte[] bajti = in.readAllBytes();
        String besedilo = new String(bajti, StandardCharsets.UTF_8);
        if (besedilo.indexOf('\uFFFD') >= 0) {
            besedilo = new String(bajti, WINDOWS_1250);
        }
        if (besedilo.startsWith("\uFEFF")) {
            besedilo = besedilo.substring(1);
        }
        return besedilo;
    }
}
