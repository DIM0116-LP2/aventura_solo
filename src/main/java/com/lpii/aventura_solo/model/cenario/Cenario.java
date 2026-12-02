package com.lpii.aventura_solo.model.cenario;

import java.util.Objects;

import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;
import lombok.Getter;

@Getter
public class Cenario implements Comparable<Cenario> {

    private final int codigo;
    private final String nome;
    private final String descricao;
    private final String opcaoEsquerda;
    private final String opcaoDireita;
    private final Inimigo inimigo;
    private final Item itemRecompensa;
    private final int efeitoVida;
    private final boolean cenarioFinal;

    public Cenario(
            int codigo,
            String nome,
            String descricao,
            String opcaoEsquerda,
            String opcaoDireita,
            Inimigo inimigo,
            Item itemRecompensa,
            int efeitoVida,
            boolean cenarioFinal
    ) {
        this.codigo = codigo;
        this.nome = Objects.requireNonNull(nome, "O nome do cenário é obrigatório.").trim();
        this.descricao = Objects.requireNonNull(descricao, "A descrição do cenário é obrigatória.").trim();
        this.opcaoEsquerda = opcaoEsquerda;
        this.opcaoDireita = opcaoDireita;
        this.inimigo = inimigo;
        this.itemRecompensa = itemRecompensa;
        this.efeitoVida = efeitoVida;
        this.cenarioFinal = cenarioFinal;
    }

    @Override
    public int compareTo(Cenario outro) {
        return Integer.compare(this.codigo, outro.codigo);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s", codigo, nome);
    }
}
