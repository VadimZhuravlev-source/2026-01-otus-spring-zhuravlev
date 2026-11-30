package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.InstallationTask;
import ru.otus.spring.moto.domain.LineKit;
import ru.otus.spring.moto.domain.MotorcycleModel;
import ru.otus.spring.moto.domain.PreparedKit;

import java.util.List;

/**
 * Закрепление заказа за сборочной линией и разбиение комплекта на операции.
 */
@Service
public class AssemblyLineService {

    private static final Logger log = LoggerFactory.getLogger(AssemblyLineService.class);

    public LineKit assignLine(PreparedKit kit, MotorcycleModel model) {
        log.info("Заказ {}: модель «{}» передана на {} (двигатель {} см³)",
                kit.orderId(), model.title(), model.assemblyLine(), model.engineCc());

        return new LineKit(
                kit.orderId(),
                kit.model(),
                kit.color(),
                kit.vin(),
                kit.frameNumber(),
                model.assemblyLine(),
                model.engineCc(),
                kit.parts());
    }

    /**
     * Splitter: комплект превращается в список монтажных операций.
     */
    public List<InstallationTask> toTasks(LineKit kit) {
        log.info("Заказ {}: комплект разбит на {} операций", kit.orderId(), kit.parts().size());
        return kit.parts().stream()
                .map(part -> new InstallationTask(kit.orderId(), part))
                .toList();
    }
}
