package com.lpii.aventura_solo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.lpii.aventura_solo.dto.CriarPlayerRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;
import com.lpii.aventura_solo.model.personagem.player.Player;
import com.lpii.aventura_solo.service.PlayerService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecursoResponse<Player> criar(@RequestBody CriarPlayerRequest request) {
        return playerService.criar(request);
    }

    @GetMapping
    public List<RecursoResponse<Player>> listarTodos(
            @RequestParam(required = false) String classe,
            @RequestParam(required = false) Boolean vivo,
            @RequestParam(required = false) Integer vidaMinima
    ) {
        return playerService.listarTodos(classe, vivo, vidaMinima);
    }

    @GetMapping("/{id}")
    public RecursoResponse<Player> buscarPorId(@PathVariable Long id) {
        return playerService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        playerService.deletar(id);
    }

    @PostMapping("/{id}/dano/{dano}")
    public RecursoResponse<Player> receberDano(@PathVariable Long id, @PathVariable int dano) {
        return playerService.receberDano(id, dano);
    }

    @PostMapping("/{id}/recuperar/{quantidade}")
    public RecursoResponse<Player> recuperarVida(@PathVariable Long id, @PathVariable int quantidade) {
        return playerService.recuperarVida(id, quantidade);
    }

    @PostMapping("/{id}/atacar/{inimigoId}")
    public RecursoResponse<Inimigo> atacarInimigo(@PathVariable Long id, @PathVariable Long inimigoId) {
        return playerService.atacarInimigo(id, inimigoId);
    }

    @GetMapping("/{id}/inventario")
    public List<Item> listarInventario(
            @PathVariable Long id,
            @RequestParam(required = false) TipoItem tipo,
            @RequestParam(required = false) Raridade raridade
    ) {
        return playerService.listarInventario(id, tipo, raridade);
    }

    @PostMapping("/{id}/inventario/adicionar/{itemId}")
    public RecursoResponse<Player> adicionarItem(@PathVariable Long id, @PathVariable Long itemId) {
        return playerService.adicionarItem(id, itemId);
    }

    @PostMapping("/{id}/inventario/usar/{indice}")
    public RecursoResponse<Player> usarItem(@PathVariable Long id, @PathVariable int indice) {
        return playerService.usarItem(id, indice);
    }

    @PostMapping("/{id}/missao/{missaoId}")
    public RecursoResponse<Player> aceitarMissao(@PathVariable Long id, @PathVariable Long missaoId) {
        return playerService.aceitarMissao(id, missaoId);
    }

    @PostMapping("/{id}/missao/concluir")
    public RecursoResponse<Player> concluirMissao(@PathVariable Long id) {
        return playerService.concluirMissao(id);
    }
}
