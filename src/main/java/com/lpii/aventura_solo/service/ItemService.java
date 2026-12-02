package com.lpii.aventura_solo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lpii.aventura_solo.controller.exception.ResourceNotFoundException;
import com.lpii.aventura_solo.dto.CriarItemRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.ItemBuilder;
import com.lpii.aventura_solo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    public RecursoResponse<Item> criar(CriarItemRequest request) {
        ItemBuilder builder = new ItemBuilder(request.nome(), request.tipo(), request.raridade());
        if (request.quantidade() != null) {
            builder.totalQuantity(request.quantidade());
        }
        if (request.heal() != null) {
            builder.with_heal(request.heal());
        }
        if (request.defense() != null) {
            builder.with_defense(request.defense());
        }
        if (request.strength() != null) {
            builder.with_strength(request.strength());
        }

        Item item = builder.build();
        Long id = itemRepository.save(item);
        return new RecursoResponse<>(id, item);
    }

    public List<RecursoResponse<Item>> listarTodos() {
        return itemRepository.findAll().entrySet().stream()
                .map(entry -> new RecursoResponse<>(entry.getKey(), entry.getValue()))
                .toList();
    }

    public RecursoResponse<Item> buscarPorId(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado com id: " + id));
        return new RecursoResponse<>(id, item);
    }

    public void deletar(Long id) {
        if (!itemRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Item não encontrado com id: " + id);
        }
    }
}
