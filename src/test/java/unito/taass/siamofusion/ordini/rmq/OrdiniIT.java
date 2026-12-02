package unito.taass.siamofusion.ordini.rmq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import tools.jackson.databind.json.JsonMapper;
import unito.taass.siamofusion.ordini.rmq.dto.VoceOrdineDTO;
import unito.taass.siamofusion.ordini.rmq.dto.event.OrdineEvent;
import unito.taass.siamofusion.ordini.rmq.dto.event.TavoloEvent;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;
import unito.taass.siamofusion.ordini.rmq.repositories.OrdiniRepo;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitContracts;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test: applicazione completa con PostgreSQL e RabbitMQ veri,
 * avviati in container da Testcontainers. Richiede Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrdiniIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired MockMvc mockMvc;
    @Autowired RabbitTemplate rabbitTemplate;
    @Autowired AmqpAdmin amqpAdmin;
    @Autowired JsonMapper jsonMapper;
    @Autowired OrdiniRepo ordiniRepo;

    // coda di prova che riceve gli eventi pubblicati dal servizio
    private String codaEventi;

    @BeforeEach
    void preparaCodaEventi() {
        // non auto-delete: deve sopravvivere a più receive successive
        codaEventi = "test-eventi-" + UUID.randomUUID();
        amqpAdmin.declareQueue(new Queue(codaEventi, true));
        amqpAdmin.declareBinding(new Binding(codaEventi, Binding.DestinationType.QUEUE,
                RabbitContracts.EXCHANGE,
                RabbitContracts.bindAllFor(RabbitContracts.ROUTING_ORDINE_PREFIX), null));
    }

    // Il DB è condiviso fra i test: ognuno usa un tavolo diverso

    @Test
    void quandoIlTavoloEOccupatoCreaUnOrdine() {
        int tavolo = 1;

        int idOrdine = occupaTavolo(tavolo);

        assertThat(ordiniRepo.findById(idOrdine)).get()
                .extracting(Ordine::getStato).isEqualTo(Ordine.Stato.creato);
    }

    @Test
    void quandoIlTavoloHaPagatoChiudeLOrdine() {
        int tavolo = 2;
        int idOrdine = occupaTavolo(tavolo);

        inviaEventoTavolo("pagato", tavolo);

        assertThat(prossimoEvento("chiuso"))
                .isEqualTo(new OrdineEvent(idOrdine, tavolo, List.of()));
        await().untilAsserted(() -> assertThat(ordiniRepo.findById(idOrdine)).get()
                .extracting(Ordine::getStato).isEqualTo(Ordine.Stato.chiuso));
    }

    @Test
    void aggiungeUnaVoceELaConferma() throws Exception {
        int tavolo = 3;
        int idOrdine = occupaTavolo(tavolo);

        // l'elemento 1 è inserito da MenuService all'avvio
        mockMvc.perform(post("/ordini/{id}/voci", idOrdine)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idElemento": 1, "numero": 2}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/ordini/{id}/conferma", idOrdine))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [ {"elementoId": 1, "quantita": 2} ]
                        """, JsonCompareMode.STRICT));

        OrdineEvent atteso = new OrdineEvent(idOrdine, tavolo,
                List.of(new VoceOrdineDTO(1, 2)));
        assertThat(prossimoEvento("in_modifica")).isEqualTo(atteso);
        assertThat(prossimoEvento("confermato")).isEqualTo(atteso);
    }

    @Test
    void confermareUnOrdineVuotoDaConflitto() throws Exception {
        int idOrdine = occupaTavolo(4);

        mockMvc.perform(put("/ordini/{id}/conferma", idOrdine))
                .andExpect(status().isConflict());

        // nessun altro evento dopo quello di creazione
        assertThat(rabbitTemplate.receive(codaEventi, 1_000)).isNull();
    }

    private void inviaEventoTavolo(String nome, int tavolo) {
        rabbitTemplate.convertAndSend(RabbitContracts.EXCHANGE,
                RabbitContracts.ROUTING_TAVOLO_PREFIX + nome,
                new TavoloEvent(tavolo));
    }

    // Occupa il tavolo e restituisce l'id dell'ordine creato
    private int occupaTavolo(int tavolo) {
        inviaEventoTavolo("occupato", tavolo);

        OrdineEvent evento = prossimoEvento("creato");
        assertThat(evento.tavoloId()).isEqualTo(tavolo);
        assertThat(evento.vociConfermate()).isEmpty();

        // l'evento può arrivare prima del commit: aspettiamo l'ordine nel DB
        await().until(() -> ordiniRepo.existsById(evento.ordineId()));
        return evento.ordineId();
    }

    private OrdineEvent prossimoEvento(String tipo) {
        Message messaggio = rabbitTemplate.receive(codaEventi, 10_000);
        assertThat(messaggio).as("evento %s", tipo).isNotNull();
        assertThat(messaggio.getMessageProperties().getReceivedRoutingKey())
                .isEqualTo(RabbitContracts.ROUTING_ORDINE_PREFIX + tipo);
        return jsonMapper.readValue(messaggio.getBody(), OrdineEvent.class);
    }
}
