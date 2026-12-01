package com.lpii.aventura_solo.dto;

public record RecursoResponse<T>(
        Long id,
        T dados
) {
}
