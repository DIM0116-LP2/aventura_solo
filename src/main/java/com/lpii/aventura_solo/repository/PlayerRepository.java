package com.lpii.aventura_solo.repository;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.lpii.aventura_solo.model.personagem.player.Player;

@Repository
public class PlayerRepository {

    private final Map<Long, Player> storage = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Long save(Player player) {
        Long id = sequence.getAndIncrement();
        storage.put(id, player);
        return id;
    }

    public Optional<Player> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Map<Long, Player> findAll() {
        return Collections.unmodifiableMap(storage);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
