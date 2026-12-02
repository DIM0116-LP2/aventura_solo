package com.lpii.aventura_solo.dto;

public record NoArvoreResponse(
        int codigo,
        String nome,
        String descricao,
        int altura,
        boolean folha,
        String opcaoEsquerda,
        String opcaoDireita,
        NoArvoreResponse esquerda,
        NoArvoreResponse direita
) {
}
