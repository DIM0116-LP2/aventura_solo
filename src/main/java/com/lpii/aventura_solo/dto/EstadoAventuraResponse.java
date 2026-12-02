package com.lpii.aventura_solo.dto;

import java.util.List;

import com.lpii.aventura_solo.model.cenario.Cenario;

public record EstadoAventuraResponse(
        Long playerId,
        String nomePlayer,
        int vidaAtual,
        boolean vivo,
        Cenario cenarioAtual,
        String opcaoEsquerda,
        String opcaoDireita,
        boolean aventuraConcluida,
        List<String> historicoCaminhos,
        String mensagemEvento
) {
}
