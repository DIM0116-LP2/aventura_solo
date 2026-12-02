package com.lpii.aventura_solo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lpii.aventura_solo.controller.exception.ResourceNotFoundException;
import com.lpii.aventura_solo.controller.exception.VidaInsuficienteException;
import com.lpii.aventura_solo.dto.CriarInimigoRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.personagem.inimigo.Esqueleto;
import com.lpii.aventura_solo.model.personagem.inimigo.Goblin;
import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;
import com.lpii.aventura_solo.model.personagem.player.Player;
import com.lpii.aventura_solo.repository.InimigoRepository;
import com.lpii.aventura_solo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InimigoService {

    private final InimigoRepository inimigoRepository;
    private final PlayerRepository playerRepository;

    public RecursoResponse<Inimigo> criar(CriarInimigoRequest request) {
        if (request.nome() == null || request.nome().isBlank()) {
            throw new IllegalArgumentException("O nome do inimigo é obrigatório.");
        }
        if (request.tipo() == null || request.tipo().isBlank()) {
            throw new IllegalArgumentException("O tipo do inimigo é obrigatório (GOBLIN ou ESQUELETO).");
        }

        int vida = request.vida() != null ? request.vida() : 100;
        if (vida <= 0) {
            throw new IllegalArgumentException("A vida do inimigo deve ser maior que zero.");
        }

        Inimigo inimigo = switch (request.tipo().trim().toUpperCase()) {
            case "GOBLIN" -> {
                int forca = request.forca() != null ? request.forca() : 10;
                if (forca <= 0) {
                    throw new IllegalArgumentException("A força do inimigo deve ser maior que zero.");
                }
                yield new Goblin(request.nome().trim(), vida, forca);
            }
            case "ESQUELETO" -> {
                int forca = request.forca() != null ? request.forca() : 7;
                if (forca <= 0) {
                    throw new IllegalArgumentException("A força do inimigo deve ser maior que zero.");
                }
                yield new Esqueleto(request.nome().trim(), vida, forca);
            }
            default -> throw new IllegalArgumentException("Tipo de inimigo inválido: " + request.tipo() + ". Use GOBLIN ou ESQUELETO.");
        };

        Long id = inimigoRepository.save(inimigo);
        return new RecursoResponse<>(id, inimigo);
    }

    public List<RecursoResponse<Inimigo>> listarTodos(String tipo, Boolean vivo) {
        return inimigoRepository.findAll().entrySet().stream()
                .filter(entry -> tipo == null || tipo.isBlank()
                        || entry.getValue().getClass().getSimpleName().equalsIgnoreCase(tipo.trim()))
                .filter(entry -> vivo == null || entry.getValue().isAlive() == vivo)
                .map(entry -> new RecursoResponse<>(entry.getKey(), entry.getValue()))
                .toList();
    }

    public RecursoResponse<Inimigo> buscarPorId(Long id) {
        Inimigo inimigo = inimigoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inimigo não encontrado com id: " + id));
        return new RecursoResponse<>(id, inimigo);
    }

    public RecursoResponse<Player> atacarPlayer(Long inimigoId, Long playerId) {
        Inimigo inimigo = inimigoRepository.findById(inimigoId)
                .orElseThrow(() -> new ResourceNotFoundException("Inimigo não encontrado com id: " + inimigoId));
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player não encontrado com id: " + playerId));

        if (!inimigo.isAlive()) {
            throw new VidaInsuficienteException("Vida insuficiente: um inimigo morto não pode atacar.");
        }

        inimigo.attack(player);
        return new RecursoResponse<>(playerId, player);
    }

    public void deletar(Long id) {
        if (!inimigoRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Inimigo não encontrado com id: " + id);
        }
    }
}
