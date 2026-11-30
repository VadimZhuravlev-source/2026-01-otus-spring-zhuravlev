package ru.otus.spring.moto.gateway;

import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import ru.otus.spring.moto.config.MotoChannels;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.AssemblyResult;

/**
 * Точка входа в процесс сборки.
 *
 * <p>Бизнес-логика вызывает {@link #assemble(AssemblyOrder)} и получает
 * {@link AssemblyResult}; всё взаимодействие с каналами скрыто за прокси.</p>
 */
@MessagingGateway
public interface MotorcycleAssemblyGateway {

    /**
     * Запускает сборку мотоцикла по заказу.
     *
     * @param order заказ с моделью, цветом и комплектом деталей
     * @return готовый к отгрузке мотоцикл либо отклонённый заказ
     */
    @Gateway(requestChannel = MotoChannels.ASSEMBLY_ORDERS)
    AssemblyResult assemble(AssemblyOrder order);
}
