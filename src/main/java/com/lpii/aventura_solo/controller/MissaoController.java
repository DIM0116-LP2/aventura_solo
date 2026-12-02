package com.lpii.aventura_solo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.lpii.aventura_solo.dto.CriarMissaoRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.missao.Missao;
import com.lpii.aventura_solo.model.missao.Recompensa;
import com.lpii.aventura_solo.service.MissaoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/missoes")
@RequiredArgsConstructor
public class MissaoController {

    private final MissaoService missaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecursoResponse<Missao> criar(@RequestBody CriarMissaoRequest request) {
        return missaoService.criar(request);
    }

    @GetMapping
    public List<RecursoResponse<Missao>> listarTodas() {
        return missaoService.listarTodas();
    }

    @GetMapping("/{id}")
    public RecursoResponse<Missao> buscarPorId(@PathVariable Long id) {
        return missaoService.buscarPorId(id);
    }

    @PostMapping("/{id}/iniciar")
    public RecursoResponse<Missao> iniciar(@PathVariable Long id) {
        return missaoService.iniciar(id);
    }

    @PostMapping("/{id}/concluir")
    public Recompensa concluir(@PathVariable Long id) {
        return missaoService.concluir(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        missaoService.deletar(id);
    }
}
