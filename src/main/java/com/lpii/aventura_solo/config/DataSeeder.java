package com.lpii.aventura_solo.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.ItemBuilder;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.missao.Missao;
import com.lpii.aventura_solo.model.missao.Recompensa;
import com.lpii.aventura_solo.model.personagem.inimigo.Esqueleto;
import com.lpii.aventura_solo.model.personagem.inimigo.Goblin;
import com.lpii.aventura_solo.model.personagem.player.Guerreiro;
import com.lpii.aventura_solo.repository.InimigoRepository;
import com.lpii.aventura_solo.repository.ItemRepository;
import com.lpii.aventura_solo.repository.MissaoRepository;
import com.lpii.aventura_solo.repository.PlayerRepository;

@Component
@RequiredArgsConstructor
public class DataSeeder {

    private final PlayerRepository playerRepository;
    private final InimigoRepository inimigoRepository;
    private final ItemRepository itemRepository;
    private final MissaoRepository missaoRepository;

    @PostConstruct
    public void seed() {
        Item pocao = new ItemBuilder("Poção de cura", TipoItem.CONSUMIVEL, Raridade.RARO)
                .with_heal(50)
                .build();
        itemRepository.save(pocao);

        Item espada = new ItemBuilder("Espada de Diamante", TipoItem.ARMAMENTO, Raridade.LENDARIO)
                .with_strength(20)
                .build();
        itemRepository.save(espada);

        missaoRepository.save(new Missao("Mate o goblin da floresta.", new Recompensa(pocao, 100)));
        missaoRepository.save(new Missao("Mate o cadáver que teve sua carne roída por vermes.", new Recompensa(espada, 12000000)));

        inimigoRepository.save(new Goblin("Jorge"));
        inimigoRepository.save(new Esqueleto("Brás Cubas"));

        playerRepository.save(new Guerreiro("Aventureiro"));
    }
}
