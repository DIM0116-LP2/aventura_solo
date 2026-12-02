package com.lpii.aventura_solo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.lpii.aventura_solo.dto.CriarItemRequest;
import com.lpii.aventura_solo.dto.RecursoResponse;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.service.ItemService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/itens")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecursoResponse<Item> criar(@RequestBody CriarItemRequest request) {
        return itemService.criar(request);
    }

    @GetMapping
    public List<RecursoResponse<Item>> listarTodos(
            @RequestParam(required = false) TipoItem tipo,
            @RequestParam(required = false) Raridade raridade,
            @RequestParam(required = false) String nome
    ) {
        return itemService.listarTodos(tipo, raridade, nome);
    }

    @GetMapping("/{id}")
    public RecursoResponse<Item> buscarPorId(@PathVariable Long id) {
        return itemService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        itemService.deletar(id);
    }
}
