package com.example.stroski.dto;

/** Surov rezultat poizvedbe: vsota in število stroškov enega meseca. */
public record VsotaMesec(Integer leto, Integer mesec, Double vsota, Long steviloTransakcij) {}
