package com.example.stroski.dto;

/** Surov rezultat poizvedbe: vsota in število stroškov ene kategorije. */
public record VsotaKategorija(Long kategorijaId, String kategorija, Double vsota, Long steviloTransakcij) {}
