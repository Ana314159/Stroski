package com.example.stroski.service;

import com.example.stroski.model.Kategorija;
import com.example.stroski.model.Strosek;
import com.example.stroski.model.Uporabnik;
import com.example.stroski.repository.KategorijaRepository;
import com.example.stroski.repository.StrosekRepository;
import com.example.stroski.repository.UporabnikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CsvServiceTest {

    @Mock
    private StrosekRepository strosekRepository;

    @Mock
    private KategorijaRepository kategorijaRepository;

    @Mock
    private UporabnikRepository uporabnikRepository;

    @Captor
    private ArgumentCaptor<List<Strosek>> shranjeniCaptor;

    private static final Long UPORABNIK_ID = 1L;

    private final Uporabnik uporabnik = mock(Uporabnik.class);

    private CsvService csvService;

    @BeforeEach
    void pripravi() {
        when(kategorijaRepository.findAll())
                .thenReturn(List.of(new Kategorija("Hrana"), new Kategorija("Prevoz")));
        when(uporabnikRepository.findById(UPORABNIK_ID)).thenReturn(Optional.of(uporabnik));
        csvService = new CsvService(strosekRepository, kategorijaRepository, uporabnikRepository);
    }

    /** Uvoz za privzetega uporabnika (ID 1). */
    private CsvService.UvozPorocilo uvozi(InputStream in) throws Exception {
        return csvService.uvozi(in, UPORABNIK_ID);
    }

    private static ByteArrayInputStream vir(String vsebina) {
        return new ByteArrayInputStream(vsebina.getBytes(StandardCharsets.UTF_8));
    }

    private static Strosek strosek(String naziv, double znesek, String kategorija, LocalDate datum) {
        return new Strosek(naziv, znesek, kategorija == null ? null : new Kategorija(kategorija), datum);
    }

    // ============================================================ IZVOZ

    @Test
    void izvoz_zapiseBomGlavoInVrsticoZDecimalnoVejico() throws Exception {
        StringWriter out = new StringWriter();

        csvService.izvozi(List.of(strosek("Kava", 2.5, "Hrana", LocalDate.of(2026, 12, 1))), out);

        assertThat(out.toString())
                .startsWith("\uFEFF")
                .contains("naziv;znesek;kategorija;datum\r\n")
                .contains("Kava;2,50;Hrana;2026-12-01\r\n");
    }

    @Test
    void izvoz_praznSeznamVrneSamoGlavo() throws Exception {
        StringWriter out = new StringWriter();

        csvService.izvozi(List.of(), out);

        assertThat(out.toString()).isEqualTo("\uFEFFnaziv;znesek;kategorija;datum\r\n");
    }

    @Test
    void izvoz_nazivSPodpicjemJeVNavednicah() throws Exception {
        StringWriter out = new StringWriter();

        csvService.izvozi(List.of(strosek("Kosilo; pijača", 8.0, "Hrana", LocalDate.of(2026, 12, 1))), out);

        assertThat(out.toString()).contains("\"Kosilo; pijača\";8,00;Hrana;2026-12-01");
    }

    @Test
    void izvoz_zavarujeCeliceKiBiPostaleFormula() throws Exception {
        StringWriter out = new StringWriter();

        csvService.izvozi(List.of(strosek("=HYPERLINK(\"x\")", 1.0, "Hrana", LocalDate.of(2026, 12, 1))), out);

        assertThat(out.toString()).contains("'=HYPERLINK");
        assertThat(out.toString()).doesNotContain(";=HYPERLINK").doesNotContain("\r\n=HYPERLINK");
    }

    @Test
    void izvoz_strosekBrezKategorijeInDatumaDaPraznaPolja() throws Exception {
        StringWriter out = new StringWriter();

        csvService.izvozi(List.of(strosek("Brez", 3.0, null, null)), out);

        assertThat(out.toString()).contains("Brez;3,00;;\r\n");
    }

    // ============================================================ UVOZ: uspeh

    @Test
    void uvoz_veljavneVrsticeSeShranijo() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\n"
                + "Kava;2,50;Hrana;2026-12-01\n"
                + "Gorivo;60.00;prevoz;1.12.2026\n";

        CsvService.UvozPorocilo porocilo = uvozi(vir(csv));

        assertThat(porocilo.uvozenih()).isEqualTo(2);
        assertThat(porocilo.zavrnjenih()).isZero();
        assertThat(porocilo.napake()).isEmpty();

        verify(strosekRepository).saveAll(shranjeniCaptor.capture());
        List<Strosek> shranjeni = shranjeniCaptor.getValue();
        assertThat(shranjeni).hasSize(2);
        assertThat(shranjeni.get(0).getNaziv()).isEqualTo("Kava");
        assertThat(shranjeni.get(0).getZnesek()).isEqualTo(2.5);
        assertThat(shranjeni.get(0).getKategorija().getNaziv()).isEqualTo("Hrana");
        assertThat(shranjeni.get(0).getDatum()).isEqualTo(LocalDate.of(2026, 12, 1));
        // ime kategorije se ujema ne glede na velikost črk; datum D.M.LLLL je sprejet
        assertThat(shranjeni.get(1).getKategorija().getNaziv()).isEqualTo("Prevoz");
        assertThat(shranjeni.get(1).getDatum()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void uvoz_sprejmeVejicoKotLocilo_BomInVelikeCrkeVGlavi() throws Exception {
        String csv = "\uFEFFNaziv,Znesek,Kategorija,Datum\nKava,\"2,50\",Hrana,2026-12-01\n";

        CsvService.UvozPorocilo porocilo = uvozi(vir(csv));

        assertThat(porocilo.uvozenih()).isEqualTo(1);
        verify(strosekRepository).saveAll(shranjeniCaptor.capture());
        assertThat(shranjeniCaptor.getValue().get(0).getZnesek()).isEqualTo(2.5);
    }

    @Test
    void uvoz_prebereWindows1250ZSumniki() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\nČevapčiči;5,00;Hrana;2026-12-01\n";
        byte[] bajti = csv.getBytes(Charset.forName("windows-1250"));

        CsvService.UvozPorocilo porocilo = uvozi(new ByteArrayInputStream(bajti));

        assertThat(porocilo.uvozenih()).isEqualTo(1);
        verify(strosekRepository).saveAll(shranjeniCaptor.capture());
        assertThat(shranjeniCaptor.getValue().get(0).getNaziv()).isEqualTo("Čevapčiči");
    }

    @Test
    void uvoz_samoGlavaBrezPodatkovUvozi0() throws Exception {
        CsvService.UvozPorocilo porocilo = uvozi(vir("naziv;znesek;kategorija;datum\n"));

        assertThat(porocilo.uvozenih()).isZero();
        assertThat(porocilo.zavrnjenih()).isZero();
    }

    @Test
    void uvoz_preskociPrazneVrstice() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\n\nKava;2,50;Hrana;2026-12-01\n\n";

        assertThat(uvozi(vir(csv)).uvozenih()).isEqualTo(1);
    }

    // ============================================================ UVOZ: napake v vrsticah

    @Test
    void uvoz_neveljavneVrsticeSePreskocijoInOpisejo() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\n"
                + "Kava;2,50;Hrana;2026-12-01\n"      // 1: ok
                + "Napaka;abc;Hrana;2026-12-01\n"      // 2: znesek
                + ";5,00;Hrana;2026-12-01\n"           // 3: prazen naziv
                + "Kino;9,00;Zabava;2026-12-01\n"      // 4: neznana kategorija
                + "Taxi;12,00;Prevoz;31.2.2026\n"      // 5: datum ne obstaja
                + "Pica;-4,00;Hrana;2026-12-01\n"      // 6: negativen znesek
                + "Manjka;1,00;Hrana\n";                // 7: premalo stolpcev

        CsvService.UvozPorocilo porocilo = uvozi(vir(csv));

        assertThat(porocilo.uvozenih()).isEqualTo(1);
        assertThat(porocilo.zavrnjenih()).isEqualTo(6);
        assertThat(porocilo.napake()).hasSize(6);
        assertThat(porocilo.napake().get(0)).startsWith("Vrstica 2:").contains("abc");
        assertThat(porocilo.napake().get(1)).startsWith("Vrstica 3:").contains("naziv");
        assertThat(porocilo.napake().get(2)).startsWith("Vrstica 4:").contains("Zabava");
        assertThat(porocilo.napake().get(3)).startsWith("Vrstica 5:").contains("datum");
        assertThat(porocilo.napake().get(4)).startsWith("Vrstica 6:").contains("pozitiven");
        assertThat(porocilo.napake().get(5)).startsWith("Vrstica 7:").contains("stolpcev");

        verify(strosekRepository).saveAll(shranjeniCaptor.capture());
        assertThat(shranjeniCaptor.getValue()).hasSize(1);
    }

    @Test
    void uvoz_predolgNazivJeZavrnjen() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\n" + "x".repeat(256) + ";1,00;Hrana;2026-12-01\n";

        CsvService.UvozPorocilo porocilo = uvozi(vir(csv));

        assertThat(porocilo.uvozenih()).isZero();
        assertThat(porocilo.napake().get(0)).contains("predolg");
    }

    @Test
    void uvoz_porociloOmejiSteviloNapakNa50_vendarStejeVse() throws Exception {
        StringBuilder csv = new StringBuilder("naziv;znesek;kategorija;datum\n");
        for (int i = 0; i < 80; i++) {
            csv.append("Napaka;abc;Hrana;2026-12-01\n");
        }

        CsvService.UvozPorocilo porocilo = uvozi(vir(csv.toString()));

        assertThat(porocilo.zavrnjenih()).isEqualTo(80);
        assertThat(porocilo.napake()).hasSize(50);
    }

    // ============================================================ UVOZ: napake v datoteki (nič se ne shrani)

    @Test
    void uvoz_praznaDatotekaVrzeIzjemo() {
        assertThatThrownBy(() -> uvozi(vir("   \n")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("prazna");
        verify(strosekRepository, never()).saveAll(anyList());
    }

    @Test
    void uvoz_manjkajociStolpecVrzeIzjemoInNicNeShrani() {
        String csv = "naziv;znesek;datum\nKava;2,50;2026-12-01\n";

        assertThatThrownBy(() -> uvozi(vir(csv)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("kategorija");
        verify(strosekRepository, never()).saveAll(anyList());
    }

    @Test
    void uvoz_prevecVrsticVrzeIzjemoInNicNeShrani() {
        StringBuilder csv = new StringBuilder("naziv;znesek;kategorija;datum\n");
        for (int i = 0; i < 5001; i++) {
            csv.append("Kava;2,50;Hrana;2026-12-01\n");
        }

        assertThatThrownBy(() -> uvozi(vir(csv.toString())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("5000");
        verify(strosekRepository, never()).saveAll(anyList());
    }

    // ============================================================ UVOZ: uporabnik

    @Test
    void uvoz_nastaviUporabnikaNaVsakemStrosku() throws Exception {
        String csv = "naziv;znesek;kategorija;datum\n"
                + "Kava;2,50;Hrana;2026-12-01\n"
                + "Gorivo;60,00;Prevoz;2026-12-02\n";

        uvozi(vir(csv));

        verify(strosekRepository).saveAll(shranjeniCaptor.capture());
        assertThat(shranjeniCaptor.getValue())
                .hasSize(2)
                .allSatisfy(s -> assertThat(s.getUporabnik()).isSameAs(uporabnik));
    }

    @Test
    void uvoz_neobstojecUporabnikVrzeIzjemoInNicNeShrani() {
        when(uporabnikRepository.findById(99L)).thenReturn(Optional.empty());
        String csv = "naziv;znesek;kategorija;datum\nKava;2,50;Hrana;2026-12-01\n";

        assertThatThrownBy(() -> csvService.uvozi(vir(csv), 99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
        verify(strosekRepository, never()).saveAll(anyList());
    }

    @Test
    void uvoz_brezIdUporabnikaVrzeIzjemoInNicNeShrani() {
        String csv = "naziv;znesek;kategorija;datum\nKava;2,50;Hrana;2026-12-01\n";

        assertThatThrownBy(() -> csvService.uvozi(vir(csv), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("uporabnika");
        verify(strosekRepository, never()).saveAll(anyList());
    }

    // ============================================================ razčlenjevanje zneska in datuma

    @Test
    void znesek_podprtiZapisi() {
        assertThat(CsvService.parsirajZnesek("12.50")).isEqualTo(12.5);
        assertThat(CsvService.parsirajZnesek("12,50")).isEqualTo(12.5);
        assertThat(CsvService.parsirajZnesek("1.234,50")).isEqualTo(1234.5);
        assertThat(CsvService.parsirajZnesek(" 7 ")).isEqualTo(7.0);
        assertThat(CsvService.parsirajZnesek("1,006")).isEqualTo(1.01); // zaokrožitev na 2 decimalki
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "0", "-5", "NaN", "Infinity", "1000000001", "12,5,3"})
    void znesek_neveljavniZapisiVrzejoIzjemo(String vnos) {
        assertThatThrownBy(() -> CsvService.parsirajZnesek(vnos))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void datum_podprtiZapisi() {
        assertThat(CsvService.parsirajDatum("2026-12-01")).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(CsvService.parsirajDatum("1.12.2026")).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(CsvService.parsirajDatum("01.12.2026")).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "danes", "2026-13-01", "31.2.2026", "2026/12/01", "12.2026"})
    void datum_neveljavniZapisiVrzejoIzjemo(String vnos) {
        assertThatThrownBy(() -> CsvService.parsirajDatum(vnos))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
