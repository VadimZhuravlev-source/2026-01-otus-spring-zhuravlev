package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.InstallationTask;
import ru.otus.spring.moto.domain.InstalledPart;
import ru.otus.spring.moto.domain.Part;

/**
 * Монтаж одной комплектующей на сборочной линии.
 */
@Service
public class InstallationService {

    private static final Logger log = LoggerFactory.getLogger(InstallationService.class);

    public InstalledPart install(InstallationTask task) {
        Part part = task.part();

        log.info("Заказ {}: установлено «{}» — {} ({}), {} мин",
                task.orderId(),
                part.type().title(),
                part.partNumber(),
                part.manufacturer(),
                part.type().laborMinutes());

        return new InstalledPart(
                task.orderId(),
                part.type(),
                part.partNumber(),
                part.type().station(),
                part.type().laborMinutes(),
                part.priceCny());
    }
}
