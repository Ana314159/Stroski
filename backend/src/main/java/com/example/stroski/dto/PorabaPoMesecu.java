package com.example.stroski.dto;

import java.math.BigDecimal;

/** Poraba enega meseca; letoMesec je v obliki "2026-12". */
public record PorabaPoMesecu(String letoMesec, BigDecimal znesek, long steviloTransakcij) {}
