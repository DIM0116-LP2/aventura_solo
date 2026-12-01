package com.lpii.aventura_solo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lpii.aventura_solo.controller.exception.ResourceNotFoundException;
import com.lpii.aventura_solo.dto.CriarMissaoRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.missao.Missao;
import com.lpii.aventura_solo.model.missao.Recompensa;
import com.lpii.aventura_solo.repository.ItemRepository;
import com.lpii.aventura_solo.repository.MissaoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MissaoService {

    private final MissaoRepository missaoRepository;
    private final ItemRepository itemRepository;

    public RecursoResponse<Missao> criar(CriarMissaoRequest request) {
        if (request.itemId() == null) {
            throw new IllegalArgumentException("itemId é obrigatório para criar uma missão.");
        }
        if (request.gold() < 0) {
            throw new IllegalArgumentException("A recompensa em ouro não pode ser negativa.");
        }

        Item item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado com id: " + request.itemId()));

        Missao missao = new Missao(request.titulo(), new Recompensa(item, request.gold()));
        Long id = missaoRepository.save(missao);
        return new RecursoResponse<>(id, missao);
    }

    public List<RecursoResponse<Missao>> listarTodas() {
        return missaoRepository.findAll().entrySet().stream()
                .map(entry -> new RecursoResponse<>(entry.getKey(), entry.getValue()))
                .toList();
    }

    public RecursoResponse<Missao> buscarPorId(Long id) {
        Missao missao = buscarEntidade(id);
        return new RecursoResponse<>(id, missao);
    }

    public RecursoResponse<Missao> iniciar(Long id) {
        Missao missao = buscarEntidade(id);
        missao.startMission();
        return new RecursoResponse<>(id, missao);
    }

    public Recompensa concluir(Long id) {
        Missao missao = buscarEntidade(id);
        return missao.endMission();
    }

    public void deletar(Long id) {
        if (!missaoRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Missão não encontrada com id: " + id);
        }
    }

    private Missao buscarEntidade(Long id) {
        return missaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Missão não encontrada com id: " + id));
    }
}
