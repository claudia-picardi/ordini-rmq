package unito.taass.siamofusion.ordini.rmq.messaging;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.core.Message;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitContracts;
import unito.taass.siamofusion.ordini.rmq.dto.event.TavoloEvent;
import unito.taass.siamofusion.ordini.rmq.services.TavoloEventHandler;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitErrorHandler;

@Component
public class RabbitSubscriber {
    private final TavoloEventHandler tavoloEventHandler;

    public RabbitSubscriber(TavoloEventHandler tavoloEventHandler) {
        this.tavoloEventHandler = tavoloEventHandler;
    }

    /* @RabbitListener(queues = RabbitConfig.TAVOLI_QUEUE_NAME)
    public void debug(Message message) {
        System.out.println("RAW payload: " + new String(message.getBody()));
        System.out.println("Headers: " + message.getMessageProperties());
    }*/

    @RabbitListener(queues = RabbitConfig.TAVOLI_QUEUE_NAME,
            errorHandler = RabbitErrorHandler.BEAN_NAME)
    public void onMessage(TavoloEvent tavoloEvent,
                          @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String key) {
        if (key.startsWith(RabbitContracts.ROUTING_TAVOLO_PREFIX)) {
            String eventName = key.substring(RabbitContracts.ROUTING_TAVOLO_PREFIX.length());
            this.tavoloEventHandler.handle(eventName, tavoloEvent);
        }
    }
}
