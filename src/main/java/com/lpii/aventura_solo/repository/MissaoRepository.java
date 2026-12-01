package com.lpii.aventura_solo.repository;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.lpii.aventura_solo.model.missao.Missao;

@Repository
public class MissaoRepository {

    private final Map<Long, Missao> storage = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Long save(Missao missao) {
        Long id = sequence.getAndIncrement();
        storage.put(id, missao);
        return id;
    }

    public Optional<Missao> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Map<Long, Missao> findAll() {
        return Collections.unmodifiableMap(storage);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
