package com.lpii.aventura_solo.repository;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.lpii.aventura_solo.model.personagem.inimigo.Inimigo;

@Repository
public class InimigoRepository {

    private final Map<Long, Inimigo> storage = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Long save(Inimigo inimigo) {
        Long id = sequence.getAndIncrement();
        storage.put(id, inimigo);
        return id;
    }

    public Optional<Inimigo> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Map<Long, Inimigo> findAll() {
        return Collections.unmodifiableMap(storage);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
