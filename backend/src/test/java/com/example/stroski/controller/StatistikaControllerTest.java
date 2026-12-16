package com.example.stroski.controller;

import com.example.stroski.dto.PorabaPoKategoriji;
import com.example.stroski.dto.PovzetekPorabe;
import com.example.stroski.service.StatistikaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatistikaController.class)
class StatistikaControllerTest {

    private static final LocalDate OD = LocalDate.of(2026, 12, 1);
    private static final LocalDate DO = LocalDate.of(2026, 12, 31);

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatistikaService statistikaService;

    @Test
    @DisplayName("Veljavna zahteva vrne 200 s povzetkom in razčlenitvijo po kategorijah")
    void statistika_veljavnoObdobje_vrne200() throws Exception {
        when(statistikaService.povzetek(1L, OD, DO)).thenReturn(new PovzetekPorabe(
                OD, DO, 31, new BigDecimal("310.00"), new BigDecimal("10.00"), 7));
        when(statistikaService.poKategorijah(1L, OD, DO)).thenReturn(List.of(
                new PorabaPoKategoriji(1L, "Hrana", new BigDecimal("250.00"), new BigDecimal("80.65"), 5),
                new PorabaPoKategoriji(2L, "Prevoz", new BigDecimal("60.00"), new BigDecimal("19.35"), 2)));

        mockMvc.perform(get("/api/statistika")
                        .param("uporabnikId", "1").param("od", "2026-12-01").param("do", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.povzetek.skupnaPoraba").value(310.00))
                .andExpect(jsonPath("$.povzetek.povprecnaDnevnaPoraba").value(10.00))
                .andExpect(jsonPath("$.povzetek.steviloTransakcij").value(7))
                .andExpect(jsonPath("$.poKategorijah.length()").value(2))
                .andExpect(jsonPath("$.poKategorijah[0].kategorija").value("Hrana"))
                .andExpect(jsonPath("$.poKategorijah[0].delez").value(80.65));
    }

    @Test
    @DisplayName("Obdobje brez podatkov vrne 200 s ničlami in praznim seznamom")
    void statistika_praznoObdobje_vrne200ZNicli() throws Exception {
        when(statistikaService.povzetek(1L, OD, DO)).thenReturn(new PovzetekPorabe(
                OD, DO, 31, new BigDecimal("0.00"), new BigDecimal("0.00"), 0));
        when(statistikaService.poKategorijah(1L, OD, DO)).thenReturn(List.of());

        mockMvc.perform(get("/api/statistika")
                        .param("uporabnikId", "1").param("od", "2026-12-01").param("do", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.povzetek.steviloTransakcij").value(0))
                .andExpect(jsonPath("$.poKategorijah.length()").value(0));
    }

    @Test
    @DisplayName("Začetni datum po končnem vrne 400 s sporočilom")
    void statistika_obratnoObdobje_vrne400() throws Exception {
        when(statistikaService.povzetek(1L, DO, OD))
                .thenThrow(new IllegalArgumentException("Začetni datum ne sme biti po končnem datumu."));

        mockMvc.perform(get("/api/statistika")
                        .param("uporabnikId", "1").param("od", "2026-12-31").param("do", "2026-12-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Začetni datum ne sme biti po končnem datumu."));
    }

    @Test
    @DisplayName("Manjkajoč ali napačno zapisan parameter vrne 400 in ne pokliče servisa")
    void statistika_neveljavniParametri_vrne400() throws Exception {
        mockMvc.perform(get("/api/statistika").param("uporabnikId", "1").param("od", "2026-12-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/statistika")
                        .param("uporabnikId", "1").param("od", "1.12.2026").param("do", "2026-12-31"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/statistika").param("od", "2026-12-01").param("do", "2026-12-31"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(statistikaService);
    }
}
