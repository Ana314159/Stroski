package com.example.stroski.dto;

/** Surov rezultat poizvedbe: vsota stroškov kategorije v mesecu. */
public record VsotaMesecKategorija(Integer leto, Integer mesec, Long kategorijaId, Double vsota) {}
