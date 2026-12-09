package com.example.stroski.service;

import com.example.stroski.dto.PrijavaZahteva;
import com.example.stroski.model.Uporabnik;
import com.example.stroski.repository.UporabnikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UporabnikServiceTest {

    @Mock
    private UporabnikRepository uporabnikRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UporabnikService uporabnikService;

    private Uporabnik testniUporabnik;

    @BeforeEach
    void nastaviPodatke() {
        // Priprava testnega uporabnika pred vsakim posameznim testom
        testniUporabnik = new Uporabnik("ana", "ana@example.com", "$2a$10$sifriranoGeslo");
    }

    @Test
    @DisplayName("Pozitivni test: uspešna prijava z veljavnim uporabniškim imenom in geslom")
    void prijavi_veljavnoUporabniskoIme_vrneUporabnika() {
        // Arrange: pripravimo zahtevo in ponaredimo odziv repozitorija ter kodirnika gesel
        PrijavaZahteva zahteva = new PrijavaZahteva("  ana  ", "geslo123");
        when(uporabnikRepository.findByUporabniskoImeIgnoreCase("ana"))
                .thenReturn(Optional.of(testniUporabnik));
        when(passwordEncoder.matches("geslo123", "$2a$10$sifriranoGeslo"))
                .thenReturn(true);

        // Act: pokličemo metodo za prijavo
        Uporabnik rezultat = uporabnikService.prijavi(zahteva);

        // Assert: preverimo, da vrnjeni uporabnik ustreza pričakovanemu
        assertNotNull(rezultat);
        assertEquals("ana", rezultat.getUporabniskoIme());
        assertEquals("ana@example.com", rezultat.getEmail());
        verify(uporabnikRepository, times(1)).findByUporabniskoImeIgnoreCase("ana");
        verify(uporabnikRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    @DisplayName("Pozitivni test: uspešna prijava z veljavnim e-poštnim naslovom in geslom")
    void prijavi_veljavenEmail_vrneUporabnika() {
        // Arrange: vnos vsebuje znak '@', zato mora storitev iskati po e-pošti (malimi črkami)
        PrijavaZahteva zahteva = new PrijavaZahteva("  ANA@Example.COM ", "geslo123");
        when(uporabnikRepository.findByEmailIgnoreCase("ana@example.com"))
                .thenReturn(Optional.of(testniUporabnik));
        when(passwordEncoder.matches("geslo123", "$2a$10$sifriranoGeslo"))
                .thenReturn(true);

        // Act: pokličemo metodo za prijavo
        Uporabnik rezultat = uporabnikService.prijavi(zahteva);

        // Assert: preverimo uspešno prijavo preko e-naslova
        assertNotNull(rezultat);
        assertEquals("ana@example.com", rezultat.getEmail());
        verify(uporabnikRepository, times(1)).findByEmailIgnoreCase("ana@example.com");
        verify(uporabnikRepository, never()).findByUporabniskoImeIgnoreCase(anyString());
    }

    @Test
    @DisplayName("Negativni test: neuspešna prijava ob neobstoječem uporabniškem imenu")
    void prijavi_neobstojecUporabnik_vrze401Unauthorized() {
        // Arrange: repozitorij ne najde uporabnika v bazi
        PrijavaZahteva zahteva = new PrijavaZahteva("neobstojec", "geslo123");
        when(uporabnikRepository.findByUporabniskoImeIgnoreCase("neobstojec"))
                .thenReturn(Optional.empty());

        // Act & Assert: pričakujemo izjemo ResponseStatusException s statusom 401 UNAUTHORIZED
        ResponseStatusException izjema = assertThrows(
                ResponseStatusException.class,
                () -> uporabnikService.prijavi(zahteva)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, izjema.getStatusCode());
        assertEquals("Napačno uporabniško ime/e-naslov ali geslo.", izjema.getReason());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Negativni test: neuspešna prijava ob neobstoječem e-poštnem naslovu")
    void prijavi_neobstojecEmail_vrze401Unauthorized() {
        // Arrange: repozitorij ne najde uporabnika s podanim e-naslovom
        PrijavaZahteva zahteva = new PrijavaZahteva("neobstojec@example.com", "geslo123");
        when(uporabnikRepository.findByEmailIgnoreCase("neobstojec@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert: pričakujemo status 401 UNAUTHORIZED brez preverjanja gesla
        ResponseStatusException izjema = assertThrows(
                ResponseStatusException.class,
                () -> uporabnikService.prijavi(zahteva)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, izjema.getStatusCode());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Negativni test: neuspešna prijava ob napačnem geslu za obstoječega uporabnika")
    void prijavi_napacnoGeslo_vrze401Unauthorized() {
        // Arrange: uporabnik obstaja, vendar se vneseno geslo ne ujema z zgoščeno vrednostjo
        PrijavaZahteva zahteva = new PrijavaZahteva("ana", "napacnoGeslo");
        when(uporabnikRepository.findByUporabniskoImeIgnoreCase("ana"))
                .thenReturn(Optional.of(testniUporabnik));
        when(passwordEncoder.matches("napacnoGeslo", "$2a$10$sifriranoGeslo"))
                .thenReturn(false);

        // Act & Assert: pričakujemo zavrnitev s statusom 401 UNAUTHORIZED
        ResponseStatusException izjema = assertThrows(
                ResponseStatusException.class,
                () -> uporabnikService.prijavi(zahteva)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, izjema.getStatusCode());
        assertEquals("Napačno uporabniško ime/e-naslov ali geslo.", izjema.getReason());
        verify(passwordEncoder, times(1)).matches("napacnoGeslo", "$2a$10$sifriranoGeslo");
    }
}
