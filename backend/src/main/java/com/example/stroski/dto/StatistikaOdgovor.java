package com.example.stroski.dto;

import java.util.List;

/** Odgovor API-ja za statistiko porabe v izbranem obdobju. */
public record StatistikaOdgovor(PovzetekPorabe povzetek, List<PorabaPoKategoriji> poKategorijah) {}
