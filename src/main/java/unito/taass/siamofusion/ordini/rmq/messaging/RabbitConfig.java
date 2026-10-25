package unito.taass.siamofusion.ordini.rmq.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import unito.taass.siamofusion.split.infrastructure.messaging.BaseRabbitConfig;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitContracts;

@Configuration
public class RabbitConfig extends BaseRabbitConfig {

    public static final String TAVOLI_QUEUE_NAME = "tavoli-to-ordini";

    @Bean
    public Queue tavoloQueue() {
        return new Queue(TAVOLI_QUEUE_NAME, true);
    }

    @Bean
    public Binding tavoloBinding(Queue tavoloQueue,
                                 TopicExchange siamofusionExchange) {
        String binding = RabbitContracts.bindAllFor(RabbitContracts.ROUTING_TAVOLO_PREFIX);
        return BindingBuilder
                .bind(tavoloQueue)
                .to(siamofusionExchange)
                .with(binding);
    }
}
