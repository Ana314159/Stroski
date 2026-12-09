package com.example.stroski.dto;

import java.math.BigDecimal;

public record LimitOdgovor(String letoMesec, BigDecimal limit, BigDecimal porabljeno,
                           BigDecimal preostanek, boolean prekoracen) {}
