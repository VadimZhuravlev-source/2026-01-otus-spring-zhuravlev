package ru.otus.spring.moto.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.store.MessageGroup;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHeaders;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.AssemblyResult;
import ru.otus.spring.moto.domain.CratedMotorcycle;
import ru.otus.spring.moto.domain.InstalledPart;
import ru.otus.spring.moto.domain.LineKit;
import ru.otus.spring.moto.domain.Motorcycle;
import ru.otus.spring.moto.domain.MotorcycleModel;
import ru.otus.spring.moto.domain.PreparedKit;
import ru.otus.spring.moto.service.AssemblyLineService;
import ru.otus.spring.moto.service.AssemblyRepository;
import ru.otus.spring.moto.service.CratingService;
import ru.otus.spring.moto.service.InstallationService;
import ru.otus.spring.moto.service.KitInspectionService;
import ru.otus.spring.moto.service.PreparationService;
import ru.otus.spring.moto.service.TestingService;

import java.time.Instant;
import java.util.List;

/**
 * Технологический процесс сборки китайского эндуро на Spring Integration.
 *
 * <pre>
 * MotorcycleAssemblyGateway (AssemblyOrder)
 *        │
 *        ▼
 * assemblyOrdersChannel ──wireTap──▶ assemblyAuditChannel (PublishSubscribe: аудит + статистика)
 *        │
 *        ▼
 *   filter (комплектность + входной контроль) ──discard──▶ reworkChannel ──▶ AssemblyResult(REJECTED)
 *        │
 *        ▼
 *   gateway ──▶ subflow «подготовка»: VIN/рама → покраска → раскладка по участкам
 *        │
 *        ▼
 *   router по модели ──▶ subflow «сборочная линия»
 *        │                ENDURO_250 → Линия A, 250 см³
 *        │                ENDURO_300 → Линия B, 300 см³
 *        │                ENDURO_450 → Линия C, 450 см³
 *        ▼
 *   enrichHeaders (orderId + контекст заказа)
 *        │
 *        ▼
 *   split: комплект ──▶ список монтажных операций
 *        │
 *        ▼
 *   install: установка каждой детали
 *        │
 *        ▼
 *   aggregate: установленные узлы ──▶ Motorcycle
 *        │
 *        ▼
 *   gateway ──▶ subflow «испытания»: обкатка → тормоза/свет → протокол
 *        │
 *        ▼
 *   упаковка в ящик ──▶ repository ──▶ AssemblyResult(READY_FOR_SHIPMENT) ──▶ ответ gateway
 * </pre>
 */
@Configuration
public class MotoAssemblyConfig {

    private static final Logger log = LoggerFactory.getLogger(MotoAssemblyConfig.class);

    // ---------------------------------------------------------------------
    // Каналы
    // ---------------------------------------------------------------------

    @Bean
    public MessageChannel assemblyOrdersChannel() {
        return new DirectChannel();
    }

    /**
     * Канал аудита специально сделан publish-subscribe: одно сообщение получают
     * сразу два подписчика — журнал аудита и сборщик статистики.
     */
    @Bean
    public MessageChannel assemblyAuditChannel() {
        return new PublishSubscribeChannel();
    }

    @Bean
    public MessageChannel reworkChannel() {
        return new DirectChannel();
    }

    // ---------------------------------------------------------------------
    // Основной процесс
    // ---------------------------------------------------------------------

    @Bean
    public IntegrationFlow motorcycleAssemblyFlow(KitInspectionService kitInspectionService,
                                                  PreparationService preparationService,
                                                  AssemblyLineService assemblyLineService,
                                                  InstallationService installationService,
                                                  TestingService testingService,
                                                  CratingService cratingService,
                                                  AssemblyRepository assemblyRepository) {
        return IntegrationFlow.from(MotoChannels.ASSEMBLY_ORDERS)
                // 1. Копия заказа уходит в аудит, основной поток продолжает работу.
                .wireTap(MotoChannels.AUDIT)

                // 2. Входной контроль: комплектность и качество деталей.
                //    Проблемный заказ уходит в discard-канал и возвращается как REJECTED.
                .filter(AssemblyOrder.class, kitInspectionService::isAcceptable,
                        filter -> filter.discardChannel(MotoChannels.REWORK))

                // 3. Подготовка вынесена в отдельный subflow (вход и выход через gateway).
                .gateway(preparationSubFlow(preparationService))

                // 4. Для каждой модели — своя сборочная линия (subflow внутри router).
                .route(PreparedKit.class, PreparedKit::model,
                        router -> router
                                .subFlowMapping(MotorcycleModel.ENDURO_250,
                                        lineSubFlow(assemblyLineService, MotorcycleModel.ENDURO_250))
                                .subFlowMapping(MotorcycleModel.ENDURO_300,
                                        lineSubFlow(assemblyLineService, MotorcycleModel.ENDURO_300))
                                .subFlowMapping(MotorcycleModel.ENDURO_450,
                                        lineSubFlow(assemblyLineService, MotorcycleModel.ENDURO_450)))

                // 5. Контекст заказа в заголовках нужен после split для агрегации.
                .enrichHeaders(headers -> headers
                        .headerFunction(MotoHeaders.ORDER_ID, message -> lineKit(message).orderId())
                        .headerFunction(MotoHeaders.MODEL, message -> lineKit(message).model())
                        .headerFunction(MotoHeaders.COLOR, message -> lineKit(message).color())
                        .headerFunction(MotoHeaders.VIN, message -> lineKit(message).vin())
                        .headerFunction(MotoHeaders.FRAME_NUMBER, message -> lineKit(message).frameNumber())
                        .headerFunction(MotoHeaders.ASSEMBLY_LINE, message -> lineKit(message).assemblyLine())
                        .headerFunction(MotoHeaders.ENGINE_CC, message -> lineKit(message).engineCc()))

                // 6. Splitter: комплект разбивается на отдельные монтажные операции.
                .split(LineKit.class, assemblyLineService::toTasks)

                // 7. Каждая деталь устанавливается своей операцией.
                .handle(installationService, "install")

                // 8. Aggregator: установленные узлы собираются в готовый мотоцикл.
                .aggregate(aggregator -> aggregator
                        .correlationStrategy(message -> message.getHeaders().get(MotoHeaders.ORDER_ID))
                        .outputProcessor(this::assembleMotorcycle))

                // 9. Заводские испытания — ещё один in-out subflow.
                .gateway(finalTestSubFlow(testingService))

                // 10. Упаковка, преобразование результата и сохранение.
                .handle(cratingService, "crate")
                .transform(CratedMotorcycle.class, AssemblyResult::from)
                .handle(assemblyRepository, "save")

                // Ответ вернётся в MessagingGateway через заголовок replyChannel.
                .get();
    }

    // ---------------------------------------------------------------------
    // Subflows
    // ---------------------------------------------------------------------

    /**
     * Subflow подготовки: получает {@link AssemblyOrder}, возвращает {@link PreparedKit}.
     */
    private IntegrationFlow preparationSubFlow(PreparationService preparationService) {
        return flow -> flow
                .handle(preparationService, "prepare")
                .handle(preparationService, "paintFrame")
                .handle(preparationService, "sortByStation");
    }

    /**
     * Subflow конкретной сборочной линии. Линия и объём двигателя выбираются по модели.
     */
    private IntegrationFlow lineSubFlow(AssemblyLineService assemblyLineService, MotorcycleModel model) {
        return flow -> flow
                .transform(PreparedKit.class, kit -> assemblyLineService.assignLine(kit, model));
    }

    /**
     * Subflow заводских испытаний: {@link Motorcycle} → {@link ru.otus.spring.moto.domain.TestedMotorcycle}.
     */
    private IntegrationFlow finalTestSubFlow(TestingService testingService) {
        return flow -> flow
                .handle(testingService, "runIn")
                .handle(testingService, "checkSafety")
                .handle(testingService, "createReport");
    }

    // ---------------------------------------------------------------------
    // Вспомогательная логика
    // ---------------------------------------------------------------------

    /**
     * Собирает установленные узлы в готовый мотоцикл.
     */
    private Motorcycle assembleMotorcycle(MessageGroup group) {
        List<InstalledPart> installedParts = group.getMessages().stream()
                .map(Message::getPayload)
                .map(InstalledPart.class::cast)
                .toList();

        MessageHeaders headers = group.getOne().getHeaders();
        String orderId = (String) headers.get(MotoHeaders.ORDER_ID);
        MotorcycleModel model = (MotorcycleModel) headers.get(MotoHeaders.MODEL);
        String color = (String) headers.get(MotoHeaders.COLOR);
        String vin = (String) headers.get(MotoHeaders.VIN);
        String frameNumber = (String) headers.get(MotoHeaders.FRAME_NUMBER);
        String assemblyLine = (String) headers.get(MotoHeaders.ASSEMBLY_LINE);
        int engineCc = ((Number) headers.get(MotoHeaders.ENGINE_CC)).intValue();

        int totalLaborMinutes = installedParts.stream()
                .mapToInt(InstalledPart::laborMinutes)
                .sum();
        double partsCostCny = round(installedParts.stream()
                .mapToDouble(InstalledPart::priceCny)
                .sum());

        log.info("Заказ {}: агрегировано {} узлов, трудозатраты {} мин, стоимость {} CNY",
                orderId, installedParts.size(), totalLaborMinutes, partsCostCny);

        return new Motorcycle(
                orderId,
                model,
                color,
                vin,
                frameNumber,
                assemblyLine,
                engineCc,
                installedParts,
                totalLaborMinutes,
                partsCostCny,
                Instant.now());
    }

    private static LineKit lineKit(Message<?> message) {
        return (LineKit) message.getPayload();
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
