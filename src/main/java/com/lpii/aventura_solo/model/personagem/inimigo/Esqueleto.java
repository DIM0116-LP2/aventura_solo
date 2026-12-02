package com.lpii.aventura_solo.model.personagem.inimigo;

import com.lpii.aventura_solo.model.personagem.Combatente;
import lombok.Getter;

@Getter
public class Esqueleto extends Inimigo{

    private boolean revived;
    private final int strength;

    public String getTipo() {
        return "Esqueleto";
    }

    public Esqueleto(String name){
        this(name, 100, 7);
    }
    public Esqueleto(String name, int life, int strength){
        super(name, life);
        this.revived = false;
        this.strength = strength;
    }

    @Override
    public void attack(Combatente target){
        System.out.printf("%s throws a bone at you!\n", this.get_name());
        target.takeDamage(this.strength);
    }

    @Override
    public void die(){
        if(!revived){
            System.out.printf("The %s shuddered and collapsed into a pile of bones. But it quickly reassembled itself!\n", this.get_name());
            this.heal(this.get_init_life() / 2);
            this.revived = true;
        } else {
            System.out.printf("The %s turned to dust. Among the dust, there were a few good prizes.\n", this.get_name());
            //possibilidade de implementar ganho de moedas
        }
    }
    @Override
    public String toString(){
        return String.format("%s | ESQUELETO | life: %d | alive: %b \n", this.get_name(), this.get_life(), isAlive());
    }
}
