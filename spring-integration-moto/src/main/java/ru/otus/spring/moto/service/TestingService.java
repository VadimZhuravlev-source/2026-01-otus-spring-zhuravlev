package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.otus.spring.moto.domain.Motorcycle;
import ru.otus.spring.moto.domain.TestChecklist;
import ru.otus.spring.moto.domain.TestReport;
import ru.otus.spring.moto.domain.TestSession;
import ru.otus.spring.moto.domain.TestedMotorcycle;

/**
 * Заводские испытания: обкатка двигателя, проверка тормозов и света,
 * формирование протокола.
 */
@Service
public class TestingService {

    private static final Logger log = LoggerFactory.getLogger(TestingService.class);

    public TestSession runIn(Motorcycle motorcycle) {
        int maxSpeed = 110 + motorcycle.engineCc() / 5;
        double powerHp = motorcycle.engineCc() / 10.0;

        log.info("Заказ {}: обкатка двигателя {} см³ на стенде — максимум {} км/ч, {} л.с.",
                motorcycle.orderId(), motorcycle.engineCc(), maxSpeed, powerHp);

        return new TestSession(
                motorcycle,
                new TestChecklist(true, false, false, maxSpeed, powerHp));
    }

    public TestSession checkSafety(TestSession session) {
        log.info("Заказ {}: проверка тормозов и освещения",
                session.motorcycle().orderId());

        TestChecklist checklist = session.checklist();
        return new TestSession(
                session.motorcycle(),
                new TestChecklist(
                        checklist.engineOk(),
                        true,
                        true,
                        checklist.maxSpeedKmh(),
                        checklist.powerHp()));
    }

    public TestedMotorcycle createReport(TestSession session) {
        TestChecklist checklist = session.checklist();
        boolean passed = checklist.engineOk() && checklist.brakesOk() && checklist.lightsOk();

        TestReport report = new TestReport(
                passed,
                checklist.engineOk(),
                checklist.brakesOk(),
                checklist.lightsOk(),
                checklist.maxSpeedKmh(),
                checklist.powerHp(),
                passed ? "Заводские испытания пройдены" : "Заводские испытания не пройдены");

        log.info("Заказ {}: испытания завершены, статус — {}",
                session.motorcycle().orderId(),
                passed ? "ПРОЙДЕНЫ" : "НЕ ПРОЙДЕНЫ");

        return new TestedMotorcycle(session.motorcycle(), report);
    }
}
