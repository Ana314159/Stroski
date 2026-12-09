package com.example.stroski.controller;

import com.example.stroski.dto.LimitOdgovor;
import com.example.stroski.dto.LimitZahteva;
import com.example.stroski.service.LimitService;
import jakarta.validation.Valid;
import java.time.YearMonth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/limit")
@CrossOrigin(origins = "*")
public class LimitController {
    private final LimitService limitService;

    public LimitController(LimitService limitService) { this.limitService = limitService; }

    @GetMapping
    public LimitOdgovor pridobi(@RequestParam(defaultValue = "") String mesec) {
        return limitService.pridobi(mesec.isBlank() ? YearMonth.now().toString() : mesec);
    }

    @PutMapping
    public ResponseEntity<?> shrani(@Valid @RequestBody LimitZahteva zahteva) {
        return ResponseEntity.ok(limitService.shrani(zahteva));
    }
}
