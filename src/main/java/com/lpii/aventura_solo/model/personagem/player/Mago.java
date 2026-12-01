package com.lpii.aventura_solo.model.personagem.player;

import com.lpii.aventura_solo.model.personagem.Personagem;
import lombok.Getter;

@Getter
public class Mago extends Player{

    private int mana;

    public String getClasse() {
        return "Mago";
    }

    public Mago(String name){
        this(name, 100, 15);
    }
    public Mago(String name, int life, int mana){
        super(name, life);
        this.mana = mana;
    }

    @Override
    public void attack(Personagem target){
        System.out.printf("%s attacks %s.\n", this.get_name(), target.get_name());
        target.takeDamage(this.mana);
    }
    @Override
    public String toString(){
        return String.format("%s (%d Life left.).%nClasse: Mago  | Mana: %d%nGold: %d%nActive Mission:%n%s",
                             this.get_name(), this.get_life(),
                             this.mana, this.gold_qnty(),
                             (this.get_missao() == null) ? ("Sem missão ativa.") : this.get_missao()
                            );
    }

}
