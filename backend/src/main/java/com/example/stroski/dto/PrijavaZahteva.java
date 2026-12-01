package com.example.stroski.dto;

import jakarta.validation.constraints.NotBlank;


public record PrijavaZahteva(

        @NotBlank(message = "Uporabniško ime ali e-naslov je obvezen.")
        String prijava,

        @NotBlank(message = "Geslo je obvezno.")
        String geslo
) {}
