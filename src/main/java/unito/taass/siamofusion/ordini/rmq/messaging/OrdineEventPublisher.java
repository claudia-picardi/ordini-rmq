package unito.taass.siamofusion.ordini.rmq.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitContracts;
import unito.taass.siamofusion.ordini.rmq.dto.event.OrdineEvent;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;

@Component
public class OrdineEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public OrdineEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrdineEvent(String eventType, OrdineEvent payload) {
        rabbitTemplate.convertAndSend(RabbitContracts.EXCHANGE,
                RabbitContracts.ROUTING_ORDINE_PREFIX + eventType,
                payload);
    }
}
