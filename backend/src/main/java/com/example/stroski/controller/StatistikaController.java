package com.example.stroski.controller;

import com.example.stroski.dto.StatistikaOdgovor;
import com.example.stroski.dto.PorabaMesecKategorijaPrimerjava;
import com.example.stroski.service.StatistikaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistika")
@CrossOrigin(origins = "*")
public class StatistikaController {

    private final StatistikaService statistikaService;

    public StatistikaController(StatistikaService statistikaService) {
        this.statistikaService = statistikaService;
    }

    /**
     * Statistika porabe uporabnika v obdobju (datuma sta vključena).
     * Primer: GET /api/statistika?uporabnikId=1&od=2026-12-01&do=2026-12-31
     */
    @GetMapping
    public StatistikaOdgovor pridobiStatistiko(
            @RequestParam Long uporabnikId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma) {
        return new StatistikaOdgovor(
                statistikaService.povzetek(uporabnikId, od, doDatuma),
                statistikaService.poKategorijah(uporabnikId, od, doDatuma));
    }

    /**
     * Primerjava porabe izbranih kategorij po mesecih.
     * Primer: /api/statistika/primerjava?uporabnikId=1&meseci=2026-01&meseci=2026-02&kategorije=1
     * Odstotna razlika za prvi izbrani mesec je null, ker nima primerjalnega meseca.
     */
    @GetMapping("/primerjava")
    public List<PorabaMesecKategorijaPrimerjava> primerjajPorabo(
            @RequestParam Long uporabnikId,
            @RequestParam List<String> meseci,
            @RequestParam("kategorije") List<Long> kategorijaIds) {
        return statistikaService.primerjavaPoMesecihInKategorijah(uporabnikId, meseci, kategorijaIds);
    }

    // 400: neveljavno obdobje (npr. začetni datum po končnem). Manjkajoči ali napačno zapisani
    // parametri se samodejno vrnejo kot 400 že s strani Springa.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> neveljavenVnos(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("sporocilo", ex.getMessage()));
    }
}
