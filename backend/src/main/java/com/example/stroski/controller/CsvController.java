package com.example.stroski.controller;

import com.example.stroski.model.Strosek;
import com.example.stroski.service.CsvService;
import com.example.stroski.service.StrosekService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stroski")
@CrossOrigin(origins = "*")
public class CsvController {

    private final CsvService csvService;
    private final StrosekService strosekService;

    public CsvController(CsvService csvService, StrosekService strosekService) {
        this.csvService = csvService;
        this.strosekService = strosekService;
    }

    /** Izvoz stroškov v CSV; upošteva enake filtre kot seznam (naziv, kategorijaId, uporabnikId). */
    @GetMapping("/izvoz")
    public ResponseEntity<byte[]> izvoz(@RequestParam(required = false) String naziv,
                                        @RequestParam(required = false) Long kategorijaId,
                                        @RequestParam(required = false) Long uporabnikId) throws IOException {
        List<Strosek> stroski = strosekService.vrniVseStroske(naziv, kategorijaId, uporabnikId);
        StringWriter pisalec = new StringWriter();
        csvService.izvozi(stroski, pisalec);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("stroski.csv").build().toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(pisalec.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Uvoz stroškov iz CSV (multipart, polji "datoteka" in "uporabnikId"). */
    @PostMapping(value = "/uvoz", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uvoz(@RequestParam("datoteka") MultipartFile datoteka,
                                  @RequestParam("uporabnikId") Long uporabnikId) {
        if (datoteka.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("sporocilo", "Izberi CSV datoteko."));
        }
        try {
            return ResponseEntity.ok(csvService.uvozi(datoteka.getInputStream(), uporabnikId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("sporocilo", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("sporocilo", "Datoteke ni bilo mogoče prebrati."));
        }
    }
}
