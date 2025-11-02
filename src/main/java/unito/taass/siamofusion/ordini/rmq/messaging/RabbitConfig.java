package unito.taass.siamofusion.ordini.rmq.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import unito.taass.siamofusion.infrastructure.messaging.RabbitContracts;

@Configuration
public class RabbitConfig {

    public static final String TAVOLI_QUEUE_NAME = "tavoli-to-ordini";

    @Bean
    public Queue tavoloQueue() {
        return new Queue(TAVOLI_QUEUE_NAME, true);
    }

    @Bean
    public TopicExchange siamofusionExchange() {
        return new TopicExchange(RabbitContracts.EXCHANGE, true, false);
    }

    @Bean
    public Binding tavoloBinding(Queue tavoloQueue, TopicExchange siamofusionExchange) {
        String binding = RabbitContracts.bindAllFor(RabbitContracts.ROUTING_TAVOLO_PREFIX);
        return BindingBuilder
                .bind(tavoloQueue)
                .to(siamofusionExchange)
                .with(binding);
    }


    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
