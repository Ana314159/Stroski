package com.example.stroski.controller;

import com.example.stroski.model.Strosek;
import com.example.stroski.service.CsvService;
import com.example.stroski.service.StrosekService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CsvController.class)
class CsvControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CsvService csvService;

    @MockBean
    private StrosekService strosekService;

    private static MockMultipartFile csvDatoteka(String vsebina) {
        return new MockMultipartFile("datoteka", "stroski.csv", "text/csv",
                vsebina.getBytes(StandardCharsets.UTF_8));
    }

    // ---------------------------------------------------------------- izvoz

    @Test
    void izvoz_vrneCsvKotPriponko() throws Exception {
        when(strosekService.vrniVseStroske(null, null, null)).thenReturn(List.of(new Strosek()));
        doAnswer(inv -> {
            Writer pisalec = inv.getArgument(1);
            pisalec.write("naziv;znesek;kategorija;datum\r\nKava;2,50;Hrana;2026-12-01\r\n");
            return null;
        }).when(csvService).izvozi(anyList(), any(Writer.class));

        mockMvc.perform(get("/api/stroski/izvoz"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv;charset=UTF-8"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("stroski.csv")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Kava;2,50;Hrana;2026-12-01")));
    }

    @Test
    void izvoz_posljeFiltreNaStrosekService() throws Exception {
        when(strosekService.vrniVseStroske("kava", null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/stroski/izvoz").param("naziv", "kava"))
                .andExpect(status().isOk());

        verify(strosekService).vrniVseStroske("kava", null, null);
    }

    @Test
    void izvoz_posljeFilterKategorije() throws Exception {
        when(strosekService.vrniVseStroske(null, 2L, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/stroski/izvoz").param("kategorijaId", "2"))
                .andExpect(status().isOk());

        verify(strosekService).vrniVseStroske(null, 2L, null);
    }

    @Test
    void izvoz_posljeUporabnikId() throws Exception {
        when(strosekService.vrniVseStroske(null, null, 5L)).thenReturn(List.of());

        mockMvc.perform(get("/api/stroski/izvoz").param("uporabnikId", "5"))
                .andExpect(status().isOk());

        verify(strosekService).vrniVseStroske(null, null, 5L);
    }

    // ---------------------------------------------------------------- uvoz

    @Test
    void uvoz_uspehVrnePorociloInPosljeUporabnika() throws Exception {
        when(csvService.uvozi(any(), eq(7L))).thenReturn(new CsvService.UvozPorocilo(2, 1, List.of("Vrstica 3: napaka")));

        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka("naziv;znesek;kategorija;datum\n"))
                        .param("uporabnikId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uvozenih").value(2))
                .andExpect(jsonPath("$.zavrnjenih").value(1))
                .andExpect(jsonPath("$.napake[0]").value("Vrstica 3: napaka"));

        verify(csvService).uvozi(any(), eq(7L));
    }

    @Test
    void uvoz_neveljavnaDatotekaVrne400ZSporocilom() throws Exception {
        when(csvService.uvozi(any(), any())).thenThrow(new IllegalArgumentException("Manjka stolpec 'kategorija'."));

        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka("naziv;znesek\n"))
                        .param("uporabnikId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Manjka stolpec 'kategorija'."));
    }

    @Test
    void uvoz_neobstojecUporabnikVrne400ZSporocilom() throws Exception {
        when(csvService.uvozi(any(), eq(99L)))
                .thenThrow(new IllegalArgumentException("Uporabnik z ID 99 ne obstaja."));

        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka("naziv;znesek;kategorija;datum\n"))
                        .param("uporabnikId", "99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Uporabnik z ID 99 ne obstaja."));
    }

    @Test
    void uvoz_praznaDatotekaVrne400InNeKlicaStoritve() throws Exception {
        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka(""))
                        .param("uporabnikId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sporocilo").value("Izberi CSV datoteko."));

        verify(csvService, never()).uvozi(any(), any());
    }

    @Test
    void uvoz_brezUporabnikIdVrne400InNeKlicaStoritve() throws Exception {
        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka("naziv;znesek;kategorija;datum\n")))
                .andExpect(status().isBadRequest());

        verify(csvService, never()).uvozi(any(), any());
    }

    @Test
    void uvoz_ioNapakaVrne500ZSporocilom() throws Exception {
        doThrow(new IOException("disk")).when(csvService).uvozi(any(), any());

        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .file(csvDatoteka("naziv;znesek;kategorija;datum\n"))
                        .param("uporabnikId", "1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.sporocilo").value("Datoteke ni bilo mogoče prebrati."));
    }

    @Test
    void uvoz_brezDatotekeVrne400() throws Exception {
        mockMvc.perform(multipart("/api/stroski/uvoz")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .param("uporabnikId", "1"))
                .andExpect(status().isBadRequest());
    }
}
