package com.lpii.aventura_solo.dto;

public record CriarPlayerRequest(
        String nome,
        String classe,
        Integer vida,
        Integer atributoPrincipal
) {
}
