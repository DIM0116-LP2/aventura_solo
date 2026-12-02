package com.lpii.aventura_solo.model.personagem;

public interface Combatente {

    String get_name();

    int get_life();

    boolean isAlive();

    void attack(Combatente target);

    void takeDamage(int hit);

    void heal(int life_healed);
}
