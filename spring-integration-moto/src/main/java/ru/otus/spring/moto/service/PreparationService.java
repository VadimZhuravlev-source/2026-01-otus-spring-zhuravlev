package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.Part;
import ru.otus.spring.moto.domain.PreparedKit;

import java.util.Comparator;
import java.util.List;

/**
 * Подготовка комплекта: присвоение VIN и номера рамы, покраска рамы,
 * раскладка деталей по сборочным участкам.
 *
 * <p>Все три шага собраны в отдельный subflow подготовки.</p>
 */
@Service
public class PreparationService {

    private static final Logger log = LoggerFactory.getLogger(PreparationService.class);

    public PreparedKit prepare(AssemblyOrder order) {
        String vin = "VIN-" + order.orderId();
        String frameNumber = "FRAME-" + order.orderId();

        log.info("Заказ {}: присвоен VIN {}, номер рамы {}, рама зачищена",
                order.orderId(), vin, frameNumber);

        return new PreparedKit(
                order.orderId(),
                order.model(),
                order.color(),
                vin,
                frameNumber,
                order.parts(),
                "Рама зачищена");
    }

    public PreparedKit paintFrame(PreparedKit kit) {
        log.info("Заказ {}: рама {} окрашена в {} цвет",
                kit.orderId(), kit.frameNumber(), kit.color());

        return new PreparedKit(
                kit.orderId(),
                kit.model(),
                kit.color(),
                kit.vin(),
                kit.frameNumber(),
                kit.parts(),
                kit.note() + ", рама окрашена в " + kit.color() + " цвет");
    }

    public PreparedKit sortByStation(PreparedKit kit) {
        List<Part> sortedParts = kit.parts().stream()
                .sorted(Comparator.comparingInt(part -> part.type().ordinal()))
                .toList();

        log.info("Заказ {}: детали разложены по участкам в порядке сборки", kit.orderId());

        return new PreparedKit(
                kit.orderId(),
                kit.model(),
                kit.color(),
                kit.vin(),
                kit.frameNumber(),
                sortedParts,
                kit.note() + ", детали разложены по участкам");
    }
}
