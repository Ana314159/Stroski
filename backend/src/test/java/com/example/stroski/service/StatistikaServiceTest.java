package com.example.stroski.service;

import com.example.stroski.dto.PorabaPoKategoriji;
import com.example.stroski.dto.PorabaPoMesecu;
import com.example.stroski.dto.PovzetekPorabe;
import com.example.stroski.dto.VsotaKategorija;
import com.example.stroski.dto.VsotaMesec;
import com.example.stroski.dto.VsotaPovzetek;
import com.example.stroski.repository.StrosekRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatistikaServiceTest {

    private static final Long UPORABNIK = 1L;
    private static final LocalDate OD = LocalDate.of(2026, 12, 1);
    private static final LocalDate DO = LocalDate.of(2026, 12, 31);

    @Mock
    private StrosekRepository strosekRepository;

    private StatistikaService servis;

    @BeforeEach
    void setUp() {
        servis = new StatistikaService(strosekRepository);
    }

    @Test
    @DisplayName("Povzetek: povprečje = skupna poraba / število dni v obdobju (oba datuma vključena)")
    void povzetek_izracunaPovprecjePoDnevih() {
        when(strosekRepository.povzetekZaObdobje(UPORABNIK, OD, DO)).thenReturn(new VsotaPovzetek(310.0, 7L));

        PovzetekPorabe p = servis.povzetek(UPORABNIK, OD, DO);

        assertEquals(31, p.steviloDni());
        assertEquals(0, new BigDecimal("310.00").compareTo(p.skupnaPoraba()));
        assertEquals(0, new BigDecimal("10.00").compareTo(p.povprecnaDnevnaPoraba()));
        assertEquals(7, p.steviloTransakcij());
    }

    @Test
    @DisplayName("Povzetek: obdobje enega dne šteje kot 1 dan")
    void povzetek_enDan() {
        LocalDate dan = LocalDate.of(2026, 12, 5);
        when(strosekRepository.povzetekZaObdobje(UPORABNIK, dan, dan)).thenReturn(new VsotaPovzetek(12.5, 2L));

        PovzetekPorabe p = servis.povzetek(UPORABNIK, dan, dan);

        assertEquals(1, p.steviloDni());
        assertEquals(0, new BigDecimal("12.50").compareTo(p.povprecnaDnevnaPoraba()));
    }

    @Test
    @DisplayName("Povzetek: brez stroškov je vse enako 0")
    void povzetek_brezPodatkov() {
        when(strosekRepository.povzetekZaObdobje(UPORABNIK, OD, DO)).thenReturn(new VsotaPovzetek(0.0, 0L));

        PovzetekPorabe p = servis.povzetek(UPORABNIK, OD, DO);

        assertEquals(0, BigDecimal.ZERO.compareTo(p.skupnaPoraba()));
        assertEquals(0, BigDecimal.ZERO.compareTo(p.povprecnaDnevnaPoraba()));
        assertEquals(0, p.steviloTransakcij());
    }

    @Test
    @DisplayName("Po kategorijah: izračuna odstotni delež vsake kategorije")
    void poKategorijah_izracunaDelez() {
        when(strosekRepository.vsotePoKategorijah(UPORABNIK, OD, DO)).thenReturn(List.of(
                new VsotaKategorija(1L, "Hrana", 75.0, 3L),
                new VsotaKategorija(2L, "Prevoz", 25.0, 1L)));

        List<PorabaPoKategoriji> r = servis.poKategorijah(UPORABNIK, OD, DO);

        assertEquals(2, r.size());
        assertEquals("Hrana", r.get(0).kategorija());
        assertEquals(0, new BigDecimal("75.00").compareTo(r.get(0).delez()));
        assertEquals(0, new BigDecimal("25.00").compareTo(r.get(1).delez()));
        assertEquals(3, r.get(0).steviloTransakcij());
    }

    @Test
    @DisplayName("Po kategorijah: prazno obdobje vrne prazen seznam")
    void poKategorijah_brezPodatkov() {
        when(strosekRepository.vsotePoKategorijah(UPORABNIK, OD, DO)).thenReturn(List.of());

        assertTrue(servis.poKategorijah(UPORABNIK, OD, DO).isEmpty());
    }

    @Test
    @DisplayName("Po mesecih: meseci brez stroškov so vključeni z zneskom 0")
    void poMesecih_zapolniMeseceBrezPodatkov() {
        LocalDate od = LocalDate.of(2026, 11, 15);
        LocalDate doD = LocalDate.of(2027, 1, 10);
        when(strosekRepository.vsotePoMesecih(UPORABNIK, od, doD)).thenReturn(List.of(
                new VsotaMesec(2026, 11, 40.0, 2L),
                new VsotaMesec(2027, 1, 15.5, 1L)));

        List<PorabaPoMesecu> r = servis.poMesecih(UPORABNIK, od, doD);

        assertEquals(3, r.size());
        assertEquals("2026-11", r.get(0).letoMesec());
        assertEquals(0, new BigDecimal("40.00").compareTo(r.get(0).znesek()));
        assertEquals("2026-12", r.get(1).letoMesec());
        assertEquals(0, BigDecimal.ZERO.compareTo(r.get(1).znesek()));
        assertEquals(0, r.get(1).steviloTransakcij());
        assertEquals("2027-01", r.get(2).letoMesec());
        assertEquals(0, new BigDecimal("15.50").compareTo(r.get(2).znesek()));
    }

    @Test
    @DisplayName("Neveljaven vnos: začetni datum po končnem, manjkajoči datumi ali uporabnik vržejo izjemo")
    void neveljavenVnos_vrzeIzjemo() {
        assertThrows(IllegalArgumentException.class, () -> servis.povzetek(UPORABNIK, DO, OD));
        assertThrows(IllegalArgumentException.class, () -> servis.poKategorijah(UPORABNIK, null, DO));
        assertThrows(IllegalArgumentException.class, () -> servis.poMesecih(UPORABNIK, OD, null));
        assertThrows(IllegalArgumentException.class, () -> servis.povzetek(null, OD, DO));
        verifyNoInteractions(strosekRepository);
    }
}
