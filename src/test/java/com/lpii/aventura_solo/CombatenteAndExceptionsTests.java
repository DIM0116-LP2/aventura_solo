package com.lpii.aventura_solo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.lpii.aventura_solo.controller.exception.ItemIndisponivelException;
import com.lpii.aventura_solo.controller.exception.VidaInsuficienteException;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.ItemBuilder;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.personagem.Combatente;
import com.lpii.aventura_solo.model.personagem.inimigo.Esqueleto;
import com.lpii.aventura_solo.model.personagem.inimigo.Goblin;
import com.lpii.aventura_solo.model.personagem.player.Arqueiro;
import com.lpii.aventura_solo.model.personagem.player.Guerreiro;
import com.lpii.aventura_solo.model.personagem.player.Mago;
import com.lpii.aventura_solo.repository.InimigoRepository;
import com.lpii.aventura_solo.repository.ItemRepository;
import com.lpii.aventura_solo.repository.MissaoRepository;
import com.lpii.aventura_solo.repository.PlayerRepository;
import com.lpii.aventura_solo.service.PlayerService;

class CombatenteAndExceptionsTests {

    @Test
    void polimorfismoDeAtaqueViaInterfaceCombatenteDeveAplicarDanoCorreto() {
        Combatente alvo = new Goblin("Alvo de Treino", 100, 5);
        List<Combatente> atacantes = List.of(
                new Guerreiro("Conan", 100, 15),
                new Mago("Gandalf", 100, 20),
                new Arqueiro("Legolas", 100, 12),
                new Esqueleto("Ossudo", 80, 8)
        );

        atacantes.forEach(combatente -> combatente.attack(alvo));

        assertEquals(45, alvo.get_life()); // 100 - (15 + 20 + 12 + 8)
        assertTrue(alvo.isAlive());
    }

    @Test
    void curaDeveRespeitarVidaMaximaEConsumivelDeveDecrementarQuantidade() {
        Guerreiro guerreiro = new Guerreiro("Healer", 100, 15);
        guerreiro.takeDamage(35); // vida = 65

        Item pocao = new ItemBuilder("Poção Média", TipoItem.CONSUMIVEL, Raridade.COMUM)
                .totalQuantity(2)
                .with_heal(50)
                .build();
        guerreiro.add_item(pocao);

        guerreiro.use_item(0);
        assertEquals(100, guerreiro.get_life()); // limitado à vida inicial
        assertEquals(1, pocao.get_quantity());
        assertEquals(1, guerreiro.howmanyItems());
    }

    @Test
    void usarItemInexistenteOuInventarioVazioDeveLancarItemIndisponivelException() {
        Mago mago = new Mago("Merlin", 100, 20);
        assertThrows(ItemIndisponivelException.class, () -> mago.use_item(0));

        Item pocao = new ItemBuilder("Poção", TipoItem.CONSUMIVEL, Raridade.COMUM)
                .with_heal(10)
                .build();
        mago.add_item(pocao);
        assertThrows(ItemIndisponivelException.class, () -> mago.use_item(5));
    }

    @Test
    void playerMortoDeveLancarVidaInsuficienteExceptionAoAtacarOuUsarItem() {
        PlayerRepository playerRepo = new PlayerRepository();
        InimigoRepository inimigoRepo = new InimigoRepository();
        PlayerService playerService = new PlayerService(
                playerRepo, inimigoRepo, new ItemRepository(), new MissaoRepository()
        );

        Guerreiro morto = new Guerreiro("Caído", 50, 10);
        morto.takeDamage(50);
        Long playerId = playerRepo.save(morto);
        Long inimigoId = inimigoRepo.save(new Goblin("Goblin", 50, 10));

        assertThrows(VidaInsuficienteException.class, () -> playerService.atacarInimigo(playerId, inimigoId));
        assertThrows(VidaInsuficienteException.class, () -> playerService.usarItem(playerId, 0));
    }
}
