package com.example.stroski.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Osnovne statistike porabe za izbrano obdobje (datuma sta vključena). */
public record PovzetekPorabe(LocalDate od, LocalDate doDatuma, long steviloDni,
                             BigDecimal skupnaPoraba, BigDecimal povprecnaDnevnaPoraba,
                             long steviloTransakcij) {}
