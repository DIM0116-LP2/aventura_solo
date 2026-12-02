package com.lpii.aventura_solo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.lpii.aventura_solo.controller.exception.CaminhoInvalidoException;
import com.lpii.aventura_solo.controller.exception.VidaInsuficienteException;
import com.lpii.aventura_solo.dto.EstadoAventuraResponse;
import com.lpii.aventura_solo.model.arvore.AVLtree;
import com.lpii.aventura_solo.model.cenario.Cenario;
import com.lpii.aventura_solo.model.personagem.player.Guerreiro;
import com.lpii.aventura_solo.repository.PlayerRepository;
import com.lpii.aventura_solo.service.AventuraService;

class ArvoreDecisaoTests {

    @Test
    void avlTreeDeveBalancearCenariosInseridosEmOrdemCrescente() {
        AVLtree<Cenario> arvore = new AVLtree<>();
        for (int codigo : List.of(10, 20, 30, 40, 50, 60, 70)) {
            assertTrue(arvore.insert(new Cenario(codigo, "Cenário " + codigo, "Desc", null, null, null, null, 0, false)));
        }

        assertEquals(7, arvore.get_qnt_nodes());
        assertEquals(3, arvore.get_height());
        assertEquals(40, arvore.getRoot().get_data().getCodigo());
        assertEquals(20, arvore.getRoot().left().get_data().getCodigo());
        assertEquals(60, arvore.getRoot().right().get_data().getCodigo());
        assertTrue(arvore.getRoot().left().left().isLeaf());
        assertEquals(List.of(10, 20, 30, 40, 50, 60, 70),
                arvore.inOrderList().stream().map(Cenario::getCodigo).toList());
    }

    @Test
    void aventuraDeveNavegarPeloCaminhoEsquerdoAteFolhaEValidarLimites() {
        PlayerRepository playerRepository = new PlayerRepository();
        Long playerId = playerRepository.save(new Guerreiro("Arthur", 100, 20));
        AventuraService aventuraService = new AventuraService(playerRepository);

        EstadoAventuraResponse inicio = aventuraService.iniciarAventura(playerId);
        assertEquals(40, inicio.cenarioAtual().getCodigo());
        assertFalse(inicio.aventuraConcluida());

        EstadoAventuraResponse passo1 = aventuraService.escolherCaminho(playerId, "ESQUERDA");
        assertEquals(20, passo1.cenarioAtual().getCodigo());
        assertEquals("Caverna dos Goblins", passo1.cenarioAtual().getNome());
        assertEquals(2, passo1.historicoCaminhos().size());

        EstadoAventuraResponse passo2 = aventuraService.escolherCaminho(playerId, "ESQUERDA");
        assertEquals(10, passo2.cenarioAtual().getCodigo());
        assertEquals("Câmara do Tesouro", passo2.cenarioAtual().getNome());
        assertTrue(passo2.aventuraConcluida());
        assertEquals(1, playerRepository.findById(playerId).orElseThrow().howmanyItems());

        assertThrows(CaminhoInvalidoException.class,
                () -> aventuraService.escolherCaminho(playerId, "ESQUERDA"));
    }

    @Test
    void aventuraDeveAplicarCuraEArmadilhaEValidarExcecoesDeMovimentacao() {
        PlayerRepository playerRepository = new PlayerRepository();
        Guerreiro guerreiro = new Guerreiro("Lancelot", 100, 15);
        guerreiro.takeDamage(40); // vida = 60
        Long playerId = playerRepository.save(guerreiro);
        AventuraService aventuraService = new AventuraService(playerRepository);

        aventuraService.iniciarAventura(playerId);
        assertThrows(CaminhoInvalidoException.class,
                () -> aventuraService.escolherCaminho(playerId, "NORTE"));

        EstadoAventuraResponse ruinas = aventuraService.escolherCaminho(playerId, "DIREITA");
        assertEquals("Ruínas Antigas", ruinas.cenarioAtual().getNome());

        EstadoAventuraResponse santuario = aventuraService.escolherCaminho(playerId, "DIREITA");
        assertEquals("Santuário da Fonte", santuario.cenarioAtual().getNome());
        assertEquals(90, santuario.vidaAtual()); // 60 + 30 de cura
        assertTrue(santuario.aventuraConcluida());

        // Player morto não pode iniciar nem avançar
        guerreiro.takeDamage(90);
        assertFalse(guerreiro.isAlive());
        assertThrows(VidaInsuficienteException.class, () -> aventuraService.iniciarAventura(playerId));
    }
}
