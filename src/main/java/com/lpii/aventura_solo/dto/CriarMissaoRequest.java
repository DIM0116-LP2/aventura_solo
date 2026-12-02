package com.lpii.aventura_solo.dto;

public record CriarMissaoRequest(
        String titulo,
        Long itemId,
        int gold
) {
}
