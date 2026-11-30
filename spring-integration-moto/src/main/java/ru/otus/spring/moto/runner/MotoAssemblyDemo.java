package ru.otus.spring.moto.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.AssemblyResult;
import ru.otus.spring.moto.domain.MotorcycleModel;
import ru.otus.spring.moto.domain.Part;
import ru.otus.spring.moto.domain.PartType;
import ru.otus.spring.moto.domain.QualityGrade;
import ru.otus.spring.moto.gateway.MotorcycleAssemblyGateway;
import ru.otus.spring.moto.service.AssemblyStatistics;

import java.util.ArrayList;
import java.util.List;

/**
 * Демонстрационный запуск: три модели эндуро, бракованный двигатель
 * и некомплектный заказ.
 *
 * <p>Активируется профилем {@code demo}:
 * {@code mvn spring-boot:run -Dspring-boot.run.profiles=demo}</p>
 */
@Component
@Profile("demo")
public class MotoAssemblyDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MotoAssemblyDemo.class);

    private final MotorcycleAssemblyGateway gateway;
    private final AssemblyStatistics statistics;

    public MotoAssemblyDemo(MotorcycleAssemblyGateway gateway, AssemblyStatistics statistics) {
        this.gateway = gateway;
        this.statistics = statistics;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("============== ЗАВОД: СБОРКА КИТАЙСКИХ ЭНДУРО ==============");

        print(gateway.assemble(order("ORD-250", MotorcycleModel.ENDURO_250, "красный", false, false)));
        print(gateway.assemble(order("ORD-300", MotorcycleModel.ENDURO_300, "чёрный", false, false)));
        print(gateway.assemble(order("ORD-450", MotorcycleModel.ENDURO_450, "белый", false, false)));
        print(gateway.assemble(order("ORD-DEFECT", MotorcycleModel.ENDURO_250, "синий", true, false)));
        print(gateway.assemble(order("ORD-SHORT", MotorcycleModel.ENDURO_300, "серый", false, true)));

        log.info("============== ИТОГО: заказов={}, деталей={}, комплекты={} CNY ==============",
                statistics.orderCount(), statistics.partCount(), statistics.kitCostCny());
    }

    private AssemblyOrder order(String orderId,
                                MotorcycleModel model,
                                String color,
                                boolean defectiveEngine,
                                boolean incompleteKit) {
        List<Part> parts = new ArrayList<>(List.of(
                new Part("FRAME-" + orderId, PartType.FRAME, "Jincheng", QualityGrade.A, true, 18_000),
                new Part("ENG-" + orderId + "-" + model.engineCc(), PartType.ENGINE,
                        "Zongshen", QualityGrade.A, true, 65_000),
                new Part("FORK-" + orderId, PartType.FRONT_FORK, "Yuanchuang", QualityGrade.A, true, 12_000),
                new Part("SHOCK-" + orderId, PartType.REAR_SHOCK, "Yuanchuang", QualityGrade.B, true, 8_000),
                new Part("WHEEL-" + orderId, PartType.WHEEL_SET, "Qianjiang", QualityGrade.A, true, 14_000),
                new Part("BRAKE-" + orderId, PartType.BRAKE_SYSTEM, "J.Juan China", QualityGrade.A, true, 9_000),
                new Part("ELEC-" + orderId, PartType.ELECTRICS, "Lifan", QualityGrade.B, true, 7_000),
                new Part("PLASTIC-" + orderId, PartType.PLASTICS, "Kayo", QualityGrade.A, true, 3_000),
                new Part("EXHAUST-" + orderId, PartType.EXHAUST, "Qingqi", QualityGrade.B, true, 4_000),
                new Part("CHAIN-" + orderId, PartType.CHAIN_KIT, "Jincheng", QualityGrade.A, true, 2_000)));

        if (defectiveEngine) {
            parts.replaceAll(part -> part.type() == PartType.ENGINE
                    ? new Part(part.partNumber(), part.type(), part.manufacturer(),
                    QualityGrade.C, false, part.priceCny())
                    : part);
        }
        if (incompleteKit) {
            parts.removeIf(part -> part.type() == PartType.CHAIN_KIT);
        }

        return new AssemblyOrder(orderId, model, color, parts);
    }

    private void print(AssemblyResult result) {
        log.info("РЕЗУЛЬТАТ: заказ={}, модель={}, VIN={}, линия={}, узлов={}, трудозатраты={} мин, "
                        + "комплект={} CNY, испытания={}, ящик={}, статус={}, примечание={}",
                result.orderId(),
                result.model().title(),
                result.vin(),
                result.assemblyLine(),
                result.installedParts().size(),
                result.totalLaborMinutes(),
                result.partsCostCny(),
                result.testReport() != null && result.testReport().passed() ? "ПРОЙДЕНЫ" : "—",
                result.crateNumber(),
                result.status(),
                result.note());
    }
}
