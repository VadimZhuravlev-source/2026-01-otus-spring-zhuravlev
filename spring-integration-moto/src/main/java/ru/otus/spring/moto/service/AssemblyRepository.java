package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.otus.spring.moto.domain.AssemblyResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory хранилище готовых заказов.
 */
@Component
public class AssemblyRepository {

    private static final Logger log = LoggerFactory.getLogger(AssemblyRepository.class);

    private final Map<String, AssemblyResult> storage = new ConcurrentHashMap<>();

    public AssemblyResult save(AssemblyResult result) {
        storage.put(result.orderId(), result);
        log.info("Заказ {}: результат сохранён (статус {})", result.orderId(), result.status());
        return result;
    }

    public Optional<AssemblyResult> findById(String orderId) {
        return Optional.ofNullable(storage.get(orderId));
    }

    public List<AssemblyResult> findAll() {
        return List.copyOf(storage.values());
    }
}
