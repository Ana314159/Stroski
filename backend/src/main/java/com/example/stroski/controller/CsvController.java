package com.example.stroski.controller;

import com.example.stroski.service.CsvService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/stroski")
@CrossOrigin(origins = "*")
public class CsvController {

    private final CsvService csvService;

    public CsvController(CsvService csvService) {
        this.csvService = csvService;
    }

    /** Uvoz stroškov iz CSV (multipart, polje "datoteka"). */
    @PostMapping(value = "/uvoz", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uvoz(@RequestParam("datoteka") MultipartFile datoteka) {
        if (datoteka.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("sporocilo", "Izberi CSV datoteko."));
        }
        try {
            return ResponseEntity.ok(csvService.uvozi(datoteka.getInputStream()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("sporocilo", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("sporocilo", "Datoteke ni bilo mogoče prebrati."));
        }
    }
}
