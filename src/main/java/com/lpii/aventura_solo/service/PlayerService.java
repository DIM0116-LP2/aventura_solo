package com.lpii.aventura_solo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lpii.aventura_solo.controller.exception.ResourceNotFoundException;
import com.lpii.aventura_solo.controller.exception.VidaInsuficienteException;
import com.lpii.aventura_solo.dto.CriarPlayerRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.item.types.Armadura;
import com.lpii.aventura_solo.model.item.types.Armamento;
import com.lpii.aventura_solo.model.item.types.Consumivel;
import com.lpii.aventura_solo.model.missao.Missao;
import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;
import com.lpii.aventura_solo.model.personagem.player.Arqueiro;
import com.lpii.aventura_solo.model.personagem.player.Guerreiro;
import com.lpii.aventura_solo.model.personagem.player.Mago;
import com.lpii.aventura_solo.model.personagem.player.Player;
import com.lpii.aventura_solo.repository.InimigoRepository;
import com.lpii.aventura_solo.repository.ItemRepository;
import com.lpii.aventura_solo.repository.MissaoRepository;
import com.lpii.aventura_solo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final InimigoRepository inimigoRepository;
    private final ItemRepository itemRepository;
    private final MissaoRepository missaoRepository;

    public RecursoResponse<Player> criar(CriarPlayerRequest request) {
        if (request.nome() == null || request.nome().isBlank()) {
            throw new IllegalArgumentException("O nome do player é obrigatório.");
        }
        if (request.classe() == null || request.classe().isBlank()) {
            throw new IllegalArgumentException("A classe do player é obrigatória (GUERREIRO, MAGO ou ARQUEIRO).");
        }

        int vida = request.vida() != null ? request.vida() : 100;
        int atributo = request.atributoPrincipal() != null ? request.atributoPrincipal() : 15;
        if (vida <= 0 || atributo <= 0) {
            throw new IllegalArgumentException("Vida e atributo principal devem ser maiores que zero.");
        }

        Player player = switch (request.classe().trim().toUpperCase()) {
            case "GUERREIRO" -> new Guerreiro(request.nome().trim(), vida, atributo);
            case "MAGO" -> new Mago(request.nome().trim(), vida, atributo);
            case "ARQUEIRO" -> new Arqueiro(request.nome().trim(), vida, atributo);
            default -> throw new IllegalArgumentException("Classe inválida: " + request.classe() + ". Use GUERREIRO, MAGO ou ARQUEIRO.");
        };

        Long id = playerRepository.save(player);
        return new RecursoResponse<>(id, player);
    }

    public List<RecursoResponse<Player>> listarTodos(String classe, Boolean vivo, Integer vidaMinima) {
        return playerRepository.findAll().entrySet().stream()
                .filter(entry -> classe == null || classe.isBlank()
                        || entry.getValue().getClass().getSimpleName().equalsIgnoreCase(classe.trim()))
                .filter(entry -> vivo == null || entry.getValue().isAlive() == vivo)
                .filter(entry -> vidaMinima == null || entry.getValue().get_life() >= vidaMinima)
                .map(entry -> new RecursoResponse<>(entry.getKey(), entry.getValue()))
                .toList();
    }

    public RecursoResponse<Player> buscarPorId(Long id) {
        return new RecursoResponse<>(id, buscarEntidade(id));
    }

    public void deletar(Long id) {
        if (!playerRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Player não encontrado com id: " + id);
        }
    }

    public RecursoResponse<Player> receberDano(Long id, int dano) {
        Player player = buscarEntidade(id);
        player.takeDamage(dano);
        return new RecursoResponse<>(id, player);
    }

    public RecursoResponse<Player> recuperarVida(Long id, int quantidade) {
        Player player = buscarEntidade(id);
        player.heal(quantidade);
        return new RecursoResponse<>(id, player);
    }

    public RecursoResponse<Inimigo> atacarInimigo(Long playerId, Long inimigoId) {
        Player player = buscarEntidade(playerId);
        Inimigo inimigo = inimigoRepository.findById(inimigoId)
                .orElseThrow(() -> new ResourceNotFoundException("Inimigo não encontrado com id: " + inimigoId));

        if (!player.isAlive()) {
            throw new VidaInsuficienteException("Vida insuficiente: um player morto não pode atacar.");
        }

        player.attack(inimigo);
        return new RecursoResponse<>(inimigoId, inimigo);
    }

    public List<Item> listarInventario(Long playerId, TipoItem tipo, Raridade raridade) {
        Player player = buscarEntidade(playerId);
        return player.getInv().getItems().stream()
                .filter(item -> tipo == null || correspondeAoTipo(item, tipo))
                .filter(item -> raridade == null || item.get_raridade() == raridade)
                .toList();
    }

    private boolean correspondeAoTipo(Item item, TipoItem tipo) {
        return switch (tipo) {
            case ARMADURA -> item instanceof Armadura;
            case ARMAMENTO -> item instanceof Armamento;
            case CONSUMIVEL -> item instanceof Consumivel;
        };
    }

    public RecursoResponse<Player> adicionarItem(Long playerId, Long itemId) {
        Player player = buscarEntidade(playerId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado com id: " + itemId));

        player.add_item(item);
        return new RecursoResponse<>(playerId, player);
    }

    public RecursoResponse<Player> usarItem(Long playerId, int indice) {
        Player player = buscarEntidade(playerId);
        if (!player.isAlive()) {
            throw new VidaInsuficienteException("Vida insuficiente: um player morto não pode usar itens.");
        }
        player.use_item(indice);
        return new RecursoResponse<>(playerId, player);
    }

    public RecursoResponse<Player> aceitarMissao(Long playerId, Long missaoId) {
        Player player = buscarEntidade(playerId);
        Missao missao = missaoRepository.findById(missaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Missão não encontrada com id: " + missaoId));

        player.set_mission(missao);
        return new RecursoResponse<>(playerId, player);
    }

    public RecursoResponse<Player> concluirMissao(Long playerId) {
        Player player = buscarEntidade(playerId);
        player.end_mission();
        return new RecursoResponse<>(playerId, player);
    }

    private Player buscarEntidade(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player não encontrado com id: " + id));
    }
}
