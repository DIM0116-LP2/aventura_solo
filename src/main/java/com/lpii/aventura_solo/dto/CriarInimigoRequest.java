package com.lpii.aventura_solo.dto;

public record CriarInimigoRequest(
        String nome,
        String tipo,
        Integer vida,
        Integer forca
) {
}
