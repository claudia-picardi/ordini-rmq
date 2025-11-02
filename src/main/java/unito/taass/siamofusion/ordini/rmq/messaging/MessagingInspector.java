package unito.taass.siamofusion.ordini.rmq.messaging;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class MessagingInspector {

    private final ApplicationContext context;

    public MessagingInspector(ApplicationContext context) {
        this.context = context;
    }

    @PostConstruct
    public void inspect() {
        var converters = context.getBeansOfType(MessageConverter.class);
        if (converters.isEmpty()) {
            System.out.println("❌ No MessageConverter beans found — likely using SimpleMessageConverter.");
        } else {
            converters.forEach((name, converter) ->
                    System.out.println("✅ Found converter bean: " + name + " → " + converter.getClass().getName()));
        }
    }
}