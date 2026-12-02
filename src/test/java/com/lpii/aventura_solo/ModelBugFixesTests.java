package com.lpii.aventura_solo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.ItemBuilder;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.personagem.inimigo.Esqueleto;
import com.lpii.aventura_solo.model.personagem.inimigo.Goblin;
import com.lpii.aventura_solo.model.personagem.inventario.Inventario;

class ModelBugFixesTests {

    @Test
    void itemChangeQntyDeveValidarQuantidadeNegativaCorretamente() {
        Item pocao = new ItemBuilder("Poção", TipoItem.CONSUMIVEL, Raridade.COMUM)
                .totalQuantity(2)
                .with_heal(20)
                .build();

        pocao.change_qnty(3);
        assertEquals(5, pocao.get_quantity());

        pocao.change_qnty(-5);
        assertEquals(0, pocao.get_quantity());

        assertThrows(IllegalArgumentException.class, () -> pocao.change_qnty(-1));
    }

    @Test
    void inventarioToStringDeveListarItensNumerados() {
        Inventario inventario = new Inventario();
        assertTrue(inventario.toString().contains("Empty."));

        Item pocao = new ItemBuilder("Poção de Vida", TipoItem.CONSUMIVEL, Raridade.RARO)
                .with_heal(30)
                .build();
        inventario.add_item(pocao);

        String output = inventario.toString();
        assertTrue(output.contains("[ 1 ]"));
        assertTrue(output.contains("Poção de Vida"));
    }

    @Test
    void goblinToStringDeveIncluirStatusDeVida() {
        Goblin goblin = new Goblin("Jorge", 50, 10);
        String output = goblin.toString();
        assertTrue(output.contains("Jorge"));
        assertTrue(output.contains("alive: true"));
    }

    @Test
    void esqueletoDeveReviverApenasUmaVez() {
        Esqueleto esqueleto = new Esqueleto("Brás Cubas", 100, 7);
        esqueleto.takeDamage(100);
        assertTrue(esqueleto.isAlive());
        assertEquals(50, esqueleto.getLife());
        assertTrue(esqueleto.isRevived());

        esqueleto.takeDamage(50);
        assertFalse(esqueleto.isAlive());
        assertEquals(0, esqueleto.getLife());
    }
}
