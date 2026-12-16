package com.example.stroski.repository;

import com.example.stroski.dto.VsotaKategorija;
import com.example.stroski.dto.VsotaMesec;
import com.example.stroski.dto.VsotaPovzetek;
import com.example.stroski.model.Kategorija;
import com.example.stroski.model.Strosek;
import com.example.stroski.model.Uporabnik;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// poizvedbe preverim na pravi (H2) bazi, ker so napisane v JPQL
@DataJpaTest(properties = "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect")
class StrosekStatistikaRepositoryTest {

    @Autowired private StrosekRepository strosekRepository;
    @Autowired private KategorijaRepository kategorijaRepository;
    @Autowired private UporabnikRepository uporabnikRepository;

    private Uporabnik ana;
    private Uporabnik bor;
    private Kategorija hrana;
    private Kategorija prevoz;

    @BeforeEach
    void setUp() {
        ana = uporabnikRepository.save(new Uporabnik("ana", "ana@test.si", "hash"));
        bor = uporabnikRepository.save(new Uporabnik("bor", "bor@test.si", "hash"));
        hrana = kategorijaRepository.save(new Kategorija("Hrana"));
        prevoz = kategorijaRepository.save(new Kategorija("Prevoz"));

        dodaj(ana, "Kruh", 10.50, hrana, LocalDate.of(2026, 11, 30));
        dodaj(ana, "Kosilo", 20.25, hrana, LocalDate.of(2026, 12, 1));
        dodaj(ana, "Bus", 4.25, prevoz, LocalDate.of(2026, 12, 15));
        dodaj(ana, "Neznano", 5.00, null, LocalDate.of(2026, 12, 31));
        dodaj(ana, "Januar", 100.00, hrana, LocalDate.of(2027, 1, 1));
        dodaj(bor, "Tuj strošek", 999.00, hrana, LocalDate.of(2026, 12, 10));
    }

    private void dodaj(Uporabnik u, String naziv, double znesek, Kategorija k, LocalDate datum) {
        Strosek s = new Strosek(naziv, znesek, k, datum);
        s.setUporabnik(u);
        strosekRepository.save(s);
    }

    @Test
    @DisplayName("Povzetek: vsota in število vključujeta robna datuma, tujih stroškov pa ne")
    void povzetek_vkljucujeRobnaDatumaInIgnoriraDrugegaUporabnika() {
        VsotaPovzetek p = strosekRepository.povzetekZaObdobje(ana.getId(),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(29.50, p.vsota(), 0.001); // 20.25 + 4.25 + 5.00
        assertEquals(3L, p.steviloTransakcij());
    }

    @Test
    @DisplayName("Povzetek: obdobje brez stroškov vrne 0 in ne null")
    void povzetek_praznoObdobje_vrneNic() {
        VsotaPovzetek p = strosekRepository.povzetekZaObdobje(ana.getId(),
                LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31));

        assertEquals(0.0, p.vsota(), 0.001);
        assertEquals(0L, p.steviloTransakcij());
    }

    @Test
    @DisplayName("Po kategorijah: padajoče po znesku, strošek brez kategorije je v skupini 'Brez kategorije'")
    void poKategorijah_zdruziInUrediPadajoce() {
        List<VsotaKategorija> v = strosekRepository.vsotePoKategorijah(ana.getId(),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(3, v.size());
        assertEquals("Hrana", v.get(0).kategorija());
        assertEquals(20.25, v.get(0).vsota(), 0.001);
        assertEquals("Brez kategorije", v.get(1).kategorija());
        assertEquals(5.00, v.get(1).vsota(), 0.001);
        assertEquals("Prevoz", v.get(2).kategorija());
        assertEquals(4.25, v.get(2).vsota(), 0.001);
    }

    @Test
    @DisplayName("Po mesecih: stroški se združijo v mesece in uredijo po datumu")
    void poMesecih_zdruziInUredi() {
        List<VsotaMesec> v = strosekRepository.vsotePoMesecih(ana.getId(),
                LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31));

        assertEquals(3, v.size());
        assertEquals(2026, v.get(0).leto());
        assertEquals(11, v.get(0).mesec());
        assertEquals(10.50, v.get(0).vsota(), 0.001);
        assertEquals(12, v.get(1).mesec());
        assertEquals(29.50, v.get(1).vsota(), 0.001);
        assertEquals(3L, v.get(1).steviloTransakcij());
        assertEquals(2027, v.get(2).leto());
        assertEquals(1, v.get(2).mesec());
    }

    @Test
    @DisplayName("Vsota po kategorijah in po mesecih se ujema s skupno vsoto (kriterij 7)")
    void vsoteSeUjemajo() {
        LocalDate od = LocalDate.of(2026, 11, 1);
        LocalDate doD = LocalDate.of(2027, 1, 31);

        double skupaj = strosekRepository.povzetekZaObdobje(ana.getId(), od, doD).vsota();
        double poKat = strosekRepository.vsotePoKategorijah(ana.getId(), od, doD).stream()
                .mapToDouble(VsotaKategorija::vsota).sum();
        double poMes = strosekRepository.vsotePoMesecih(ana.getId(), od, doD).stream()
                .mapToDouble(VsotaMesec::vsota).sum();

        assertEquals(140.00, skupaj, 0.001);
        assertEquals(skupaj, poKat, 0.001);
        assertEquals(skupaj, poMes, 0.001);
    }
}
