package com.lpii.aventura_solo.model.item.types;

import com.lpii.aventura_solo.model.item.*;
import com.lpii.aventura_solo.model.personagem.Personagem;
import lombok.Getter;

@Getter
public final class Armamento extends Item{

    private int strength;

    public Armamento(String name, Raridade rarity, int quantity, int strength){
        super(name, rarity, quantity);
        if (strength < 1 || strength > 50){
            throw new ItemCreationException("Invalid value given to strength.", new IllegalArgumentException());
        }

        this.strength = strength;

    }

    @Override
    public void interact(Personagem p){ };
    @Override
    public String toString(){
        return String.format("%s | Armamento | Raridade: %s | Quantidade: %d%nForça: %d",
                             this.get_name(), this.get_raridade(), this.get_quantity(), this.strength);
    }
}
