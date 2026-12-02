package unito.taass.siamofusion.ordini.rmq.contracts;

import au.com.dius.pact.provider.PactVerifyProvider;
import au.com.dius.pact.provider.junit5.MessageTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import unito.taass.siamofusion.ordini.rmq.dto.event.OrdineEvent;
import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;
import unito.taass.siamofusion.ordini.rmq.messaging.OrdineEventPublisher;
import unito.taass.siamofusion.ordini.rmq.messaging.RabbitConfig;
import unito.taass.siamofusion.ordini.rmq.repositories.OrdiniRepo;
import unito.taass.siamofusion.ordini.rmq.services.MenuService;
import unito.taass.siamofusion.ordini.rmq.services.OrdiniService;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Contract test lato produttore: l'evento "ordine.confermato" generato da
 * questo servizio deve soddisfare le aspettative del consumatore "pass",
 * descritte in src/test/resources/pacts.
 */
// contesto minimo: OrdiniService e la configurazione dei messaggi,
// senza web, DB e connessione a RabbitMQ
@SpringBootTest(classes = {OrdiniService.class, RabbitConfig.class},
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Provider("ordini")
@PactFolder("src/test/resources/pacts")
class OrdineConfermatoContractTest {

    @Autowired OrdiniService service;
    @Autowired MessageConverter messageConverter;   // lo stesso usato in produzione
    @MockitoBean MenuService menuService;
    @MockitoBean OrdiniRepo ordiniRepo;
    @MockitoBean OrdineEventPublisher publisher;

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(new MessageTestTarget());
    }

    // un test per ogni interazione presente nei contratti
    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verificaContratto(PactVerificationContext context) {
        context.verifyInteraction();
    }

    // Produce il messaggio usando il codice vero del servizio
    @PactVerifyProvider("un ordine confermato")
    public String ordineConfermato() {
        ElementoMenu acqua = new ElementoMenu(ElementoMenu.Tipo.bar, "Bevande", "Acqua", 2.0);
        ReflectionTestUtils.setField(acqua, "id", 1);
        Ordine ordine = new Ordine(7);
        ReflectionTestUtils.setField(ordine, "id", 10);
        ordine.addElemento(acqua, 2);
        when(ordiniRepo.findById(10)).thenReturn(Optional.of(ordine));

        service.confermaOrdine(10);

        // catturiamo l'evento che il service ha passato al publisher
        ArgumentCaptor<OrdineEvent> evento = ArgumentCaptor.forClass(OrdineEvent.class);
        verify(publisher).publishOrdineEvent(eq("confermato"), evento.capture());
        Message messaggio = messageConverter.toMessage(evento.getValue(), new MessageProperties());
        return new String(messaggio.getBody(), StandardCharsets.UTF_8);
    }
}
