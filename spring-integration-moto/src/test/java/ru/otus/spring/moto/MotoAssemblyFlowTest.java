package ru.otus.spring.moto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.AssemblyResult;
import ru.otus.spring.moto.domain.AssemblyStatus;
import ru.otus.spring.moto.domain.InstalledPart;
import ru.otus.spring.moto.domain.MotorcycleModel;
import ru.otus.spring.moto.domain.Part;
import ru.otus.spring.moto.domain.PartType;
import ru.otus.spring.moto.domain.QualityGrade;
import ru.otus.spring.moto.gateway.MotorcycleAssemblyGateway;
import ru.otus.spring.moto.service.AssemblyRepository;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MotoAssemblyFlowTest {

    @Autowired
    private MotorcycleAssemblyGateway gateway;

    @Autowired
    private AssemblyRepository repository;

    @Test
    void enduro250IsAssembledOnLineA() {
        AssemblyResult result = gateway.assemble(order("T-250", MotorcycleModel.ENDURO_250, false, false));

        assertThat(result.status()).isEqualTo(AssemblyStatus.READY_FOR_SHIPMENT);
        assertThat(result.model()).isEqualTo(MotorcycleModel.ENDURO_250);
        assertThat(result.assemblyLine()).isEqualTo("Линия A");
        assertThat(result.engineCc()).isEqualTo(250);
        assertThat(result.vin()).isEqualTo("VIN-T-250");
        assertThat(result.frameNumber()).isEqualTo("FRAME-T-250");
        assertThat(result.installedParts()).hasSize(10);
        assertThat(result.totalLaborMinutes()).isEqualTo(350);
        assertThat(result.partsCostCny()).isEqualTo(142_000.0);
        assertThat(result.installedParts()).extracting(InstalledPart::type)
                .contains(PartType.FRAME, PartType.ENGINE, PartType.CHAIN_KIT);
        assertThat(result.testReport().passed()).isTrue();
        assertThat(result.testReport().powerHp()).isEqualTo(25.0);
        assertThat(result.testReport().maxSpeedKmh()).isEqualTo(160);
        assertThat(result.crateNumber()).isEqualTo("CRATE-T-250");
        assertThat(repository.findById("T-250")).contains(result);
    }

    @Test
    void enduro300IsAssembledOnLineB() {
        AssemblyResult result = gateway.assemble(order("T-300", MotorcycleModel.ENDURO_300, false, false));

        assertThat(result.status()).isEqualTo(AssemblyStatus.READY_FOR_SHIPMENT);
        assertThat(result.assemblyLine()).isEqualTo("Линия B");
        assertThat(result.engineCc()).isEqualTo(300);
        assertThat(result.testReport().passed()).isTrue();
        assertThat(result.testReport().powerHp()).isEqualTo(30.0);
        assertThat(result.testReport().maxSpeedKmh()).isEqualTo(170);
    }

    @Test
    void enduro450IsAssembledOnLineC() {
        AssemblyResult result = gateway.assemble(order("T-450", MotorcycleModel.ENDURO_450, false, false));

        assertThat(result.status()).isEqualTo(AssemblyStatus.READY_FOR_SHIPMENT);
        assertThat(result.assemblyLine()).isEqualTo("Линия C");
        assertThat(result.engineCc()).isEqualTo(450);
        assertThat(result.testReport().passed()).isTrue();
        assertThat(result.testReport().powerHp()).isEqualTo(45.0);
        assertThat(result.testReport().maxSpeedKmh()).isEqualTo(200);
    }

    @Test
    void defectiveEngineSendsOrderToRework() {
        AssemblyResult result = gateway.assemble(order("T-DEFECT", MotorcycleModel.ENDURO_250, true, false));

        assertThat(result.status()).isEqualTo(AssemblyStatus.REJECTED);
        assertThat(result.installedParts()).isEmpty();
        assertThat(result.testReport()).isNull();
        assertThat(result.note()).contains("брак").contains("Двигатель");
        assertThat(result.crateNumber()).isNull();
        assertThat(repository.findById("T-DEFECT")).isEmpty();
    }

    @Test
    void incompleteKitSendsOrderToRework() {
        AssemblyResult result = gateway.assemble(order("T-SHORT", MotorcycleModel.ENDURO_300, false, true));

        assertThat(result.status()).isEqualTo(AssemblyStatus.REJECTED);
        assertThat(result.note()).contains("некомплект").contains("Цепь и звёзды");
        assertThat(repository.findById("T-SHORT")).isEmpty();
    }

    private static AssemblyOrder order(String orderId,
                                       MotorcycleModel model,
                                       boolean defectiveEngine,
                                       boolean incompleteKit) {
        List<Part> parts = new ArrayList<>(List.of(
                new Part("FRAME-" + orderId, PartType.FRAME, "Jincheng", QualityGrade.A, true, 18_000),
                new Part("ENG-" + orderId, PartType.ENGINE, "Zongshen", QualityGrade.A, true, 65_000),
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

        return new AssemblyOrder(orderId, model, "тестовый", parts);
    }
}
