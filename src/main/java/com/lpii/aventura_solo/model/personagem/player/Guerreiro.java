package com.lpii.aventura_solo.model.personagem.player;

import com.lpii.aventura_solo.model.personagem.Combatente;
import lombok.Getter;

@Getter
public class Guerreiro extends Player{

    private int strength;

    public String getClasse() {
        return "Guerreiro";
    }

    public Guerreiro(String name){
        this(name, 100, 15);
    }
    public Guerreiro(String name, int life, int strength){
        super(name, life);
        this.strength = strength;
    }

    @Override
    public void attack(Combatente target){
        System.out.printf("%s attacks %s.\n", this.get_name(), target.get_name());
        target.takeDamage(this.strength);
    }
    @Override
    public String toString(){
        return String.format("%s (%d Life left.).%nClasse: Guerreiro  | Força: %d%nGold: %d%nActive Mission:%n%s",
                             this.get_name(), this.get_life(),
                             this.strength, this.gold_qnty(),
                             (this.get_missao() == null) ? ("Sem missão ativa.") : this.get_missao()
                            );
    }

}
