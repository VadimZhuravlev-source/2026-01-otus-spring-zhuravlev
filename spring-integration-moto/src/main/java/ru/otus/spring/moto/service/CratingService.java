package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.CratedMotorcycle;
import ru.otus.spring.moto.domain.Motorcycle;
import ru.otus.spring.moto.domain.TestedMotorcycle;

import java.time.Instant;

/**
 * Упаковка прошедшего испытания мотоцикла в транспортный ящик.
 */
@Service
public class CratingService {

    private static final Logger log = LoggerFactory.getLogger(CratingService.class);

    public CratedMotorcycle crate(TestedMotorcycle tested) {
        Motorcycle motorcycle = tested.motorcycle();
        String crateNumber = "CRATE-" + motorcycle.orderId();

        log.info("Заказ {}: мотоцикл {} упакован в ящик {}",
                motorcycle.orderId(), motorcycle.vin(), crateNumber);

        return new CratedMotorcycle(tested, crateNumber, Instant.now());
    }
}
