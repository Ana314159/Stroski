package com.example.stroski.controller;

import com.example.stroski.exception.PodvojenUporabnikException;
import com.example.stroski.model.Uporabnik;
import com.example.stroski.service.UporabnikService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit testi HTTP sloja registracije (POST /api/auth/registracija):
 * validacija vhoda, statusne kode in oblika odgovora. UporabnikService je nadomeščen z mockom.
 */
@WebMvcTest(AuthController.class) // naloži samo web sloj (controller + handler napak), brez baze
class AuthControllerTest {

    @Autowired  //sam vstavi poteben objekt(MockMvc)
    private MockMvc mockMvc;

    @MockBean  //mock znotraj springa-ustvari lažni objekt
    private UporabnikService uporabnikService;

    private static String json(String ime, String email, String geslo) {
        return String.format("{\"uporabniskoIme\":\"%s\",\"email\":\"%s\",\"geslo\":\"%s\"}", ime, email, geslo);
    }

    @Test
    @DisplayName("Pozitiven scenarij: veljavna registracija vrne 201 in podatke uporabnika brez gesla")
    void registracija_veljavniPodatki_vrne201BrezGesla() throws Exception {
        Uporabnik uporabnik = new Uporabnik("janez", "janez@example.com", "SKRIT_HASH");
        uporabnik.setId(5L);
        when(uporabnikService.registriraj(any())).thenReturn(uporabnik);

        mockMvc.perform(post("/api/auth/registracija")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("janez", "janez@example.com", "Geslo1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.uporabniskoIme").value("janez"))
                .andExpect(jsonPath("$.email").value("janez@example.com"))
                .andExpect(jsonPath("$.vloga").value("UPORABNIK"))
                // občutljivi podatki ne smejo uiti odjemalcu
                .andExpect(jsonPath("$.gesloHash").doesNotExist())
                .andExpect(jsonPath("$.geslo").doesNotExist());
    }

    @ParameterizedTest(name = "neveljavno polje ''{3}'' -> 400")
    @CsvSource({
            "ab,          janez@example.com, Geslo1234, uporabniskoIme", // prekratko uporabniško ime
            "Janez Novak, janez@example.com, Geslo1234, uporabniskoIme", // presledek ni dovoljen
            "janez,       ni-email,          Geslo1234, email",          // e-naslov brez @
            "janez,       janez@example.com, kratko1,   geslo",          // geslo krajše od 8 znakov
            "janez,       janez@example.com, samocrke,  geslo"           // geslo brez številke
    })
    @DisplayName("Negativen scenarij: neveljavni vnosi vrnejo 400 s sporočilom za polje in ne kličejo servisa")
    void registracija_neveljavniVnos_vrne400InNeKlicaServisa(String ime, String email, String geslo, String polje)
            throws Exception {
        mockMvc.perform(post("/api/auth/registracija")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ime, email, geslo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Podatki niso veljavni."))
                .andExpect(jsonPath("$.napake." + polje).exists());

        verify(uporabnikService, never()).registriraj(any());
    }

    @Test
    @DisplayName("Negativen scenarij: obstoječe uporabniško ime vrne 409 z napako ob pravem polju")
    void registracija_podvojenUporabnik_vrne409() throws Exception {
        when(uporabnikService.registriraj(any()))
                .thenThrow(new PodvojenUporabnikException("Ime je zasedeno.", "uporabniskoIme"));

        mockMvc.perform(post("/api/auth/registracija")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("janez", "janez@example.com", "Geslo1234")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.sporocilo").value("Ime je zasedeno."))
                .andExpect(jsonPath("$.napake.uporabniskoIme").value("Ime je zasedeno."));
    }
}
