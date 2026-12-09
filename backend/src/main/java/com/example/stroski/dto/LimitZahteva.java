package com.example.stroski.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record LimitZahteva(
        @NotBlank @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "Mesec mora biti v obliki YYYY-MM.") String letoMesec,
        @NotNull @DecimalMin(value = "0.00", inclusive = false, message = "Limit mora biti večji od 0.") @Digits(integer = 10, fraction = 2, message = "Limit lahko vsebuje največ dve decimalni mesti.") BigDecimal znesek) {}
