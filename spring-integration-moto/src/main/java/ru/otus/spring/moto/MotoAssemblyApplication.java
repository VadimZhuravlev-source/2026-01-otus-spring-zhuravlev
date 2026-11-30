package ru.otus.spring.moto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;
import ru.otus.spring.moto.support.ConsoleEncoding;

/**
 * Демонстрационное приложение: заводская сборка китайского эндуро
 * на Spring Integration.
 *
 * <p>Процесс описан в {@link ru.otus.spring.moto.config.MotoAssemblyConfig}
 * с использованием Java DSL: MessagingGateway, subflow, filter, router,
 * splitter, aggregator, wireTap и service activator.</p>
 */
@SpringBootApplication
@EnableIntegration
@IntegrationComponentScan
public class MotoAssemblyApplication {

    public static void main(String[] args) {
        // Кодировку консоли нужно знать до инициализации логирования,
        // иначе русский текст уйдёт не в той кодировке.
        ConsoleEncoding.configure();
        SpringApplication.run(MotoAssemblyApplication.class, args);
    }
}
