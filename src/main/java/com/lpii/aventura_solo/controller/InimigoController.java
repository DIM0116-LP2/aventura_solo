package com.lpii.aventura_solo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.lpii.aventura_solo.dto.CriarInimigoRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;
import com.lpii.aventura_solo.model.personagem.player.Player;
import com.lpii.aventura_solo.service.InimigoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inimigos")
@RequiredArgsConstructor
public class InimigoController {

    private final InimigoService inimigoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecursoResponse<Inimigo> criar(@RequestBody CriarInimigoRequest request) {
        return inimigoService.criar(request);
    }

    @GetMapping
    public List<RecursoResponse<Inimigo>> listarTodos(
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Boolean vivo
    ) {
        return inimigoService.listarTodos(tipo, vivo);
    }

    @GetMapping("/{id}")
    public RecursoResponse<Inimigo> buscarPorId(@PathVariable Long id) {
        return inimigoService.buscarPorId(id);
    }

    @PostMapping("/{id}/atacar/{playerId}")
    public RecursoResponse<Player> atacarPlayer(@PathVariable Long id, @PathVariable Long playerId) {
        return inimigoService.atacarPlayer(id, playerId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        inimigoService.deletar(id);
    }
}
