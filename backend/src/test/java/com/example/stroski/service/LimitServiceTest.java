package com.example.stroski.service;

import com.example.stroski.dto.LimitOdgovor;
import com.example.stroski.dto.LimitZahteva;
import com.example.stroski.model.MesecniLimit;
import com.example.stroski.repository.MesecniLimitRepository;
import com.example.stroski.repository.StrosekRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // mockanje repotov
class LimitServiceTest {

    @Mock // lažni repo za mesečne limite brez poseganja v bazo
    private MesecniLimitRepository limitRepository;

    @Mock
    private StrosekRepository strosekRepository;

    private LimitService limitService;

    @BeforeEach // pred vsakim testom pripravim čisto instanco servisa
    void setUp() {
        limitService = new LimitService(limitRepository, strosekRepository);
    }

    @ParameterizedTest // testiranje več pogojev (pod limitom, točno na limitu, čez limit)
    @CsvSource({
        "500.00, 120.00, 380.00, false", // pod limitom: preostanek 380.00, ni prekoračen
        "500.00, 500.00, 0.00, false",   // porabljeno == limit -> še ni prekoračen (porabljeno.compareTo(limit) > 0 je false)
        "500.00, 525.50, -25.50, true"   // čez limit: preostanek -25.50, prekoracen = true
    })
    @DisplayName("Pridobivanje limita: izračun preostanka in stanja prekoračitve za različne porabe")
    void pridobi_razlicnaPorabaGledeNaLimit_vrnePravilenIzracun(
            String limitStr, String porabljenoStr, String pricakovaniPreostanekStr, boolean pricakovanaPrekoracitev) {
        // pripravim vhodne podatke in mock odgovore repozitorijev
        String mesec = "2026-12";
        MesecniLimit zapis = new MesecniLimit();
        zapis.setLetoMesec(mesec);
        zapis.setZnesek(new BigDecimal(limitStr));

        when(strosekRepository.vsotaZaObdobje(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal(porabljenoStr));
        when(limitRepository.findByLetoMesec(mesec)).thenReturn(Optional.of(zapis));

        // izvedem metodo da pridobim limit in izracun preostanka 
        LimitOdgovor odgovor = limitService.pridobi(mesec);

        // preverim da je vse pravilno izracunano in vrnjeno
        assertEquals(mesec, odgovor.letoMesec());
        assertEquals(0, new BigDecimal(limitStr).compareTo(odgovor.limit()));
        assertEquals(0, new BigDecimal(porabljenoStr).compareTo(odgovor.porabljeno()));
        assertEquals(0, new BigDecimal(pricakovaniPreostanekStr).compareTo(odgovor.preostanek()));
        assertEquals(pricakovanaPrekoracitev, odgovor.prekoracen());
    }

    @Test // klasičen test za pozitivni scenarij brez nastavljenega limita
    @DisplayName("Pozitiven scenarij: če za mesec limit še ne obstaja, vrne limit null in preostanek null")
    void pridobi_brezNastavljenegaLimita_vrneNullLimitInPreostanek() {
        // primer, ko uporabnik za izbrani mesec še ni nastavil limita, ima pa že neke stroške
        String mesec = "2026-11";
        when(strosekRepository.vsotaZaObdobje(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1)))
                .thenReturn(new BigDecimal("85.00"));
        when(limitRepository.findByLetoMesec(mesec)).thenReturn(Optional.empty());

        LimitOdgovor odgovor = limitService.pridobi(mesec);

        assertEquals(mesec, odgovor.letoMesec());
        assertNull(odgovor.limit());
        assertEquals(0, new BigDecimal("85.00").compareTo(odgovor.porabljeno()));
        assertNull(odgovor.preostanek());
        assertFalse(odgovor.prekoracen());
    }

    @Test
    @DisplayName("Pozitiven scenarij: shranjevanje novega limita zaokroži na 2 decimalni mesti in shrani v repozitorij")
    void shrani_novMesecniLimit_shraniZnesekInVrnePosodobljenoStanje() {
        // testiram shranjevanje novega limita in nadaljnji klic pridobi() znotraj metode shrani()
        LimitZahteva zahteva = new LimitZahteva("2026-12", new BigDecimal("600.5"));
        when(limitRepository.findByLetoMesec("2026-12")).thenReturn(Optional.empty());
        when(strosekRepository.vsotaZaObdobje(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("200.00"));

        // ko shrani() pokliče pridobi(), naj repo vrne shranjen limit
        MesecniLimit shranjen = new MesecniLimit();
        shranjen.setLetoMesec("2026-12");
        shranjen.setZnesek(new BigDecimal("600.50"));
        when(limitRepository.findByLetoMesec("2026-12"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(shranjen));

        LimitOdgovor odgovor = limitService.shrani(zahteva);

        // preverim, da se je znesek shranil s scale 2 in da je preostanek 400.50
        verify(limitRepository).save(argThat(l ->
                "2026-12".equals(l.getLetoMesec()) &&
                new BigDecimal("600.50").compareTo(l.getZnesek()) == 0 &&
                l.getZnesek().scale() == 2
        ));
        assertEquals(0, new BigDecimal("400.50").compareTo(odgovor.preostanek()));
        assertFalse(odgovor.prekoracen());
    }

    @Test
    @DisplayName("Negativen scenarij: neveljaven zapis meseca sproži DateTimeParseException in ne shrani limita")
    void shrani_neveljavenFormatMeseca_vrzeIzjemoBrezaShranjevanja() {
        // YearMonth.parse() mora zavrniti napačen format meseca in preprečiti klic save()
        LimitZahteva neveljavnaZahteva = new LimitZahteva("2026-13", new BigDecimal("300.00"));

        assertThrows(DateTimeParseException.class, () -> limitService.shrani(neveljavnaZahteva));
        verify(limitRepository, never()).save(any());
    }
}