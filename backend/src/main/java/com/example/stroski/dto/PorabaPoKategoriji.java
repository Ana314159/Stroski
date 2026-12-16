package com.example.stroski.dto;

import java.math.BigDecimal;

/** Poraba ene kategorije v obdobju; delez je v odstotkih (0-100) glede na skupno porabo. */
public record PorabaPoKategoriji(Long kategorijaId, String kategorija, BigDecimal znesek,
                                 BigDecimal delez, long steviloTransakcij) {}
