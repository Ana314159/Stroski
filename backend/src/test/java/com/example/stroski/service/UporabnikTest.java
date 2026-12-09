package com.example.stroski.service;

import com.example.stroski.dto.RegistracijaZahteva;
import com.example.stroski.exception.PodvojenUporabnikException;
import com.example.stroski.model.Uporabnik;
import com.example.stroski.repository.UporabnikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit testi za funkcionalnost REGISTRACIJE (UporabnikService.registriraj).
 * Repozitorij in encoder gesel sta nadomeščena z Mockito mocki, zato testi ne potrebujejo baze.
 */
@ExtendWith(MockitoExtension.class) // vklopi Mockito (inicializacija @Mock polj)
class UporabnikTest {

    @Mock // lažni repozitorij uporabnikov - brez prave baze
    private UporabnikRepository uporabnikRepository;

    @Mock // lažni encoder: vrednost "hasha" določimo sami
    private PasswordEncoder passwordEncoder;

    private UporabnikService uporabnikService;

    @BeforeEach // pred vsakim testom pripravimo čisto instanco servisa
    void setUp() {
        uporabnikService = new UporabnikService(uporabnikRepository, passwordEncoder);
    }

    @Test
    @DisplayName("Pozitiven scenarij: registracija počisti vnos, geslo shrani kot hash in vrne uporabnika")
    void registriraj_veljavniPodatki_shraniUporabnikaZHashiranimGeslom() {
        // vnos z odvečnimi presledki in velikimi črkami v e-naslovu
        RegistracijaZahteva zahteva = new RegistracijaZahteva("  Janez_123 ", "  Janez@Example.COM ", "Geslo1234");
        when(passwordEncoder.encode("Geslo1234")).thenReturn("HASH_GESLA");
        // saveAndFlush vrne isti objekt, kot ga je dobil (kot prava baza)
        when(uporabnikRepository.saveAndFlush(any(Uporabnik.class))).thenAnswer(inv -> inv.getArgument(0));

        Uporabnik rezultat = uporabnikService.registriraj(zahteva);

        // preverimo, kaj se je dejansko poslalo v repozitorij
        ArgumentCaptor<Uporabnik> captor = ArgumentCaptor.forClass(Uporabnik.class);
        verify(uporabnikRepository).saveAndFlush(captor.capture());
        Uporabnik shranjen = captor.getValue();

        assertThat(shranjen.getUporabniskoIme()).isEqualTo("Janez_123");      // brez presledkov
        assertThat(shranjen.getEmail()).isEqualTo("janez@example.com");        // trim + male črke
        assertThat(shranjen.getGesloHash()).isEqualTo("HASH_GESLA")            // shranjen hash ...
                .isNotEqualTo("Geslo1234");                                    // ... nikoli geslo v čistopisu
        assertThat(shranjen.getVloga()).isEqualTo("UPORABNIK");                // privzeta vloga
        assertThat(shranjen.getDatumRegistracije()).isNotNull();
        assertThat(rezultat).isSameAs(shranjen);
    }

    @Test
    @DisplayName("Negativen scenarij: zasedeno uporabniško ime (neodvisno od velikosti črk) vrže izjemo in ne shrani")
    void registriraj_zasedenoUporabniskoIme_vrzeIzjemoBrezShranjevanja() {
        when(uporabnikRepository.existsByUporabniskoImeIgnoreCase("janez")).thenReturn(true);
        RegistracijaZahteva zahteva = new RegistracijaZahteva("janez", "nov@example.com", "Geslo1234");

        assertThatThrownBy(() -> uporabnikService.registriraj(zahteva))
                .isInstanceOf(PodvojenUporabnikException.class)
                .satisfies(e -> assertThat(((PodvojenUporabnikException) e).getPolje()).isEqualTo("uporabniskoIme"));

        verify(uporabnikRepository, never()).saveAndFlush(any());
        verifyNoInteractions(passwordEncoder); // geslo se sploh ne hashira, če registracija ni dovoljena
    }

    @Test
    @DisplayName("Negativen scenarij: že registriran e-naslov vrže izjemo za polje 'email' in ne shrani")
    void registriraj_zasedenEmail_vrzeIzjemoBrezShranjevanja() {
        // e-naslov se pred preverjanjem normalizira (trim + male črke)
        when(uporabnikRepository.existsByEmailIgnoreCase("janez@example.com")).thenReturn(true);
        RegistracijaZahteva zahteva = new RegistracijaZahteva("drugoIme", " JANEZ@example.com ", "Geslo1234");

        assertThatThrownBy(() -> uporabnikService.registriraj(zahteva))
                .isInstanceOf(PodvojenUporabnikException.class)
                .satisfies(e -> assertThat(((PodvojenUporabnikException) e).getPolje()).isEqualTo("email"));

        verify(uporabnikRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Negativen scenarij: kršitev unikatne omejitve v bazi (hkratna registracija) se pretvori v PodvojenUporabnikException")
    void registriraj_krsitevOmejitveVBazi_vrzePodvojenUporabnikException() {
        // obe preverjanji (exists...) sta prešli, a je med njima in shranjevanjem nekdo drug vnesel istega uporabnika
        when(passwordEncoder.encode("Geslo1234")).thenReturn("HASH");
        when(uporabnikRepository.saveAndFlush(any(Uporabnik.class)))
                .thenThrow(new DataIntegrityViolationException("uq_uporabnik_ime"));
        RegistracijaZahteva zahteva = new RegistracijaZahteva("janez", "janez@example.com", "Geslo1234");

        assertThatThrownBy(() -> uporabnikService.registriraj(zahteva))
                .isInstanceOf(PodvojenUporabnikException.class)
                .satisfies(e -> assertThat(((PodvojenUporabnikException) e).getPolje()).isNull());
    }
}
