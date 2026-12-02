package com.lpii.aventura_solo.dto;

import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;

public record CriarItemRequest(
        String nome,
        TipoItem tipo,
        Raridade raridade,
        Integer quantidade,
        Integer heal,
        Integer defense,
        Integer strength
) {
}
