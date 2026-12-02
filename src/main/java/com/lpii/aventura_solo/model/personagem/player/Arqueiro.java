package com.lpii.aventura_solo.model.personagem.player;

import com.lpii.aventura_solo.model.personagem.Combatente;
import lombok.Getter;

@Getter
public class Arqueiro extends Player{

    private int dexterity;

    public String getClasse() {
        return "Arqueiro";
    }

    public Arqueiro(String name){
        this(name, 100, 15);
    }
    public Arqueiro(String name, int life, int dexterity){
        super(name, life);
        this.dexterity = dexterity;
    }

    @Override
    public void attack(Combatente target){
        System.out.printf("%s attacks %s.\n", this.get_name(), target.get_name());
        target.takeDamage(this.dexterity);
    }
    @Override
    public String toString(){
        return String.format("%s (%d Life left.).%nClasse: Arqueiro  | Destreza: %d%nGold: %d%nActive Mission:%n%s",
                             this.get_name(), this.get_life(),
                             this.dexterity, this.gold_qnty(),
                             (this.get_missao() == null) ? ("Sem missão ativa.") : this.get_missao()
                            );
    }

}
