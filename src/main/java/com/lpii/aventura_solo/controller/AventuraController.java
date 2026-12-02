package com.lpii.aventura_solo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.lpii.aventura_solo.dto.EstadoAventuraResponse;
import com.lpii.aventura_solo.dto.NoArvoreResponse;
import com.lpii.aventura_solo.model.cenario.Cenario;
import com.lpii.aventura_solo.service.AventuraService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/aventura")
@RequiredArgsConstructor
public class AventuraController {

    private final AventuraService aventuraService;

    @GetMapping("/arvore")
    public NoArvoreResponse obterArvore() {
        return aventuraService.obterArvore();
    }

    @GetMapping("/cenarios")
    public List<Cenario> listarCenarios() {
        return aventuraService.listarCenarios();
    }

    @PostMapping("/{playerId}/iniciar")
    public EstadoAventuraResponse iniciarAventura(@PathVariable Long playerId) {
        return aventuraService.iniciarAventura(playerId);
    }

    @GetMapping("/{playerId}/cenario-atual")
    public EstadoAventuraResponse consultarCenarioAtual(@PathVariable Long playerId) {
        return aventuraService.consultarCenarioAtual(playerId);
    }

    @PostMapping("/{playerId}/escolher/{direcao}")
    public EstadoAventuraResponse escolherCaminho(@PathVariable Long playerId, @PathVariable String direcao) {
        return aventuraService.escolherCaminho(playerId, direcao);
    }
}
