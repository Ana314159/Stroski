package com.example.stroski.controller;

import com.example.stroski.service.CsvService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CsvController.class)
class CsvControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CsvService csvService;

    private static MockMultipartFile csvDatoteka(String vsebina) {
        return new MockMultipartFile("datoteka", "stroski.csv", "text/csv",
                vsebina.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void uvoz_uspehVrnePorocilo() throws Exception {
        when(csvService.uvozi(any())).thenReturn(new CsvService.UvozPorocilo(2, 1, List.of("Vrstica 3: napaka")));

        mockMvc.perform(multipart("/api/stroski/uvoz").file(csvDatoteka("naziv;znesek;kategorija;datum\n")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uvozenih").value(2))
                .andExpect(jsonPath("$.zavrnjenih").value(1))
                .andExpect(jsonPath("$.napake[0]").value("Vrstica 3: napaka"));
    }

    @Test
    void uvoz_neveljavnaDatotekaVrne400ZSporocilom() throws Exception {
        when(csvService.uvozi(any())).thenThrow(new IllegalArgumentException("Manjka stolpec 'kategorija'."));

        mockMvc.perform(multipart("/api/stroski/uvoz").file(csvDatoteka("naziv;znesek\n")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Manjka stolpec 'kategorija'."));
    }

    @Test
    void uvoz_praznaDatotekaVrne400InNeKlicaStoritve() throws Exception {
        mockMvc.perform(multipart("/api/stroski/uvoz").file(csvDatoteka("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Izberi CSV datoteko."));

        verify(csvService, never()).uvozi(any());
    }

    @Test
    void uvoz_ioNapakaVrne500ZSporocilom() throws Exception {
        doThrow(new IOException("disk")).when(csvService).uvozi(any());

        mockMvc.perform(multipart("/api/stroski/uvoz").file(csvDatoteka("naziv;znesek;kategorija;datum\n")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.sporocilo").value("Datoteke ni bilo mogoče prebrati."));
    }

    @Test
    void uvoz_brezDatotekeVrne400() throws Exception {
        mockMvc.perform(multipart("/api/stroski/uvoz").contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest());
    }
}
