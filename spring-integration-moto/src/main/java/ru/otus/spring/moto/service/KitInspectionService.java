package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.Part;
import ru.otus.spring.moto.domain.PartType;
import ru.otus.spring.moto.domain.QualityGrade;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Входной контроль комплекта: проверка комплектности и качества деталей.
 *
 * <p>Используется как предикат фильтра в основном потоке.</p>
 */
@Service
public class KitInspectionService {

    private static final Logger log = LoggerFactory.getLogger(KitInspectionService.class);

    public boolean isAcceptable(AssemblyOrder order) {
        boolean acceptable = rejectionReason(order) == null;
        if (acceptable) {
            log.info("Заказ {}: комплект принят, деталей {}, сумма {} CNY",
                    order.orderId(),
                    order.parts().size(),
                    order.parts().stream().mapToDouble(Part::priceCny).sum());
        }
        return acceptable;
    }

    /**
     * @return причина отказа или {@code null}, если комплект пригоден к сборке
     */
    public String rejectionReason(AssemblyOrder order) {
        Set<PartType> presentTypes = order.parts().stream()
                .map(Part::type)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(PartType.class)));

        Set<PartType> missing = EnumSet.allOf(PartType.class);
        missing.removeAll(presentTypes);
        if (!missing.isEmpty()) {
            return "некомплект: отсутствуют " + missing.stream()
                    .map(PartType::title)
                    .collect(Collectors.joining(", "));
        }

        List<Part> defective = order.parts().stream()
                .filter(part -> !part.incomingInspectionPassed())
                .toList();
        if (!defective.isEmpty()) {
            return "брак на входном контроле: " + defective.stream()
                    .map(part -> "%s (%s)".formatted(part.partNumber(), part.type().title()))
                    .collect(Collectors.joining(", "));
        }

        List<Part> gradeC = order.parts().stream()
                .filter(part -> part.grade() == QualityGrade.C)
                .toList();
        if (!gradeC.isEmpty()) {
            return "детали класса C не допускаются к сборке: " + gradeC.stream()
                    .map(part -> "%s (%s)".formatted(part.partNumber(), part.type().title()))
                    .collect(Collectors.joining(", "));
        }

        return null;
    }
}
