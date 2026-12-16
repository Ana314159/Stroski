package com.example.stroski.dto;

import java.math.BigDecimal;

/** Poraba kategorije v mesecu in sprememba glede na predhodni izbrani mesec. */
public record PorabaMesecKategorijaPrimerjava(
        String mesec,
        Long kategorijaId,
        BigDecimal poraba,
        String primerjaniMesec,
        BigDecimal primerjanaPoraba,
        BigDecimal absolutnaRazlika,
        BigDecimal odstotnaRazlika) {}
