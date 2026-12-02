package com.lpii.aventura_solo.model.personagem.player;

import java.util.Objects;

import com.lpii.aventura_solo.controller.exception.ItemIndisponivelException;
import com.lpii.aventura_solo.model.personagem.Personagem;
import com.lpii.aventura_solo.model.missao.*;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.personagem.inventario.Inventario;

import java.util.ArrayList;
import lombok.Getter;

@Getter
public abstract class Player extends Personagem{

    private Inventario inv;
    private Missao mission;
    private int gold;

    // [ I ] CONSTRUCTORS
    public Player(String name, int life){
        super(name, life);
        this.inv = new Inventario();
        this.gold = 0;
    }
    public Player(String name){
        this(name, 100);
    }

    // [ II ] METHODS
    protected Missao get_missao(){ return this.mission; }
    protected final int gold_qnty(){ return this.gold; }
    public void show_inventory(){
        System.out.printf("   ===%s's inventory===%n%s%n", this.get_name(), (this.inv.empty()) ? ("   Empty.") : this.inv);
    }
    public int howmanyItems(){ return this.inv.size(); }

    public final void add_item(Item item){
        inv.add_item(item);
        System.out.printf("%s got an item!%nItem: %s%n%n", this.get_name(), item);
    }
    public void use_item(int idx){
        if (this.inv.empty()) {
            throw new ItemIndisponivelException("Inventário vazio. Nenhum item disponível para uso.");
        }
        if (idx < 0 || idx >= this.inv.size()) {
            throw new ItemIndisponivelException("Item indisponível no índice informado: " + idx);
        }
        Item used = this.inv.get(idx);
        if (used.get_quantity() <= 0) {
            throw new ItemIndisponivelException("Item sem quantidade disponível: " + used.get_name());
        }
        used.interact(this);
        if (used.get_quantity() > 0){
            inv.add_item(used);
        }
    }
    public final void starting_inventory(ArrayList <Item> items){
        this.inv = new Inventario();
        for (Item item : items)
            inv.add_item(item);
    }
    public void add_money(int money){
        if (money < 0){
            throw new IllegalArgumentException("Illegal argument for the add_money method.");
        }

        this.gold += money;
    }
    public void set_mission(Missao mission){
        this.mission = Objects.requireNonNull(mission);
        this.mission.startMission();
        System.out.printf("\n\n%s accepted a mission!%nMission:%n%s%n%n", this.get_name(), this.mission);
    }
    public void end_mission(){
        if (this.mission == null){
            throw new IllegalStateException("Player não possui missão ativa.");
        }
        Recompensa prize = this.mission.endMission();
        this.add_money(prize.getGold());
        inv.add_item(prize.getItem());
        mission = null;
        System.out.printf("\n\nMISSION SUCCESS!\nWell done, %s.%nYour prize was:%n%s%n%d Gold.\n\n",
                          this.get_name(), prize.getItem(), prize.getGold());
    }

    // [ III ] OVERRIDE METHODS
    @Override
    public void die(){
        System.out.printf("%s died.", this.get_name());
    }

}
