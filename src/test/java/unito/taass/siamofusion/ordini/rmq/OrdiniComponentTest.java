package unito.taass.siamofusion.ordini.rmq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import unito.taass.siamofusion.ordini.rmq.dto.VoceOrdineDTO;
import unito.taass.siamofusion.ordini.rmq.dto.event.OrdineEvent;
import unito.taass.siamofusion.ordini.rmq.dto.event.TavoloEvent;
import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;
import unito.taass.siamofusion.ordini.rmq.messaging.OrdineEventPublisher;
import unito.taass.siamofusion.ordini.rmq.messaging.RabbitSubscriber;
import unito.taass.siamofusion.ordini.rmq.repositories.ElementiMenuRepo;
import unito.taass.siamofusion.ordini.rmq.repositories.OrdiniRepo;
import unito.taass.siamofusion.ordini.rmq.services.MenuService;
import unito.taass.siamofusion.ordini.rmq.services.OrdiniService;
import unito.taass.siamofusion.ordini.rmq.services.TavoloEventHandler;
import unito.taass.siamofusion.split.infrastructure.configuration.InfrastructureAutoConfiguration;
import unito.taass.siamofusion.split.infrastructure.messaging.RabbitContracts;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Component test del microservizio: controller, subscriber e service sono veri,
 * repository e publisher sono mock. Non servono né DB né RabbitMQ.
 */
@WebMvcTest
@Import({OrdiniService.class, MenuService.class,
        TavoloEventHandler.class, RabbitSubscriber.class})
// gestione degli errori fornita da sf-infrastructure (eccezioni -> status HTTP)
@ImportAutoConfiguration(InfrastructureAutoConfiguration.class)
class OrdiniComponentTest {

    private static final int TAVOLO = 7;
    private static final int ID_ORDINE = 10;

    @Autowired MockMvc mockMvc;
    @Autowired RabbitSubscriber subscriber;

    @MockitoBean OrdiniRepo ordiniRepo;
    @MockitoBean ElementiMenuRepo elementiMenuRepo;
    @MockitoBean OrdineEventPublisher publisher;

    private Ordine ordine;

    @BeforeEach
    void setUp() {
        ElementoMenu acqua = new ElementoMenu(ElementoMenu.Tipo.bar, "Bevande", "Acqua", 2.0);
        ReflectionTestUtils.setField(acqua, "id", 1);
        when(elementiMenuRepo.findById(1)).thenReturn(Optional.of(acqua));

        ordine = new Ordine(TAVOLO);
        ReflectionTestUtils.setField(ordine, "id", ID_ORDINE);
        when(ordiniRepo.findById(ID_ORDINE)).thenReturn(Optional.of(ordine));
    }

    private void arrivaEvento(String nome) {
        subscriber.onMessage(new TavoloEvent(TAVOLO),
                RabbitContracts.ROUTING_TAVOLO_PREFIX + nome);
    }

    @Test
    void quandoIlTavoloEOccupatoCreaUnOrdine() {
        when(ordiniRepo.save(any(Ordine.class))).thenReturn(ordine);

        arrivaEvento("occupato");

        verify(ordiniRepo).save(any(Ordine.class));
        verify(publisher).publishOrdineEvent("creato",
                new OrdineEvent(ID_ORDINE, TAVOLO, List.of()));
    }

    @Test
    void quandoIlTavoloHaPagatoChiudeLOrdine() {
        when(ordiniRepo.findByTavoloIdAndStatoNot(TAVOLO, Ordine.Stato.chiuso))
                .thenReturn(Optional.of(ordine));

        arrivaEvento("pagato");

        verify(publisher).publishOrdineEvent("chiuso",
                new OrdineEvent(ID_ORDINE, TAVOLO, List.of()));
    }

    @Test
    void aggiungeUnaVoceELaConferma() throws Exception {
        mockMvc.perform(post("/ordini/{id}/voci", ID_ORDINE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idElemento": 1, "numero": 2}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/ordini/{id}/conferma", ID_ORDINE))
                .andExpect(status().isOk())
                // body della risposta
                .andExpect(content().json("""
                        [ {"elementoId": 1, "quantita": 2} ]
                        """, JsonCompareMode.STRICT));

        // payload degli eventi (sono record: il confronto usa equals)
        OrdineEvent atteso = new OrdineEvent(ID_ORDINE, TAVOLO,
                List.of(new VoceOrdineDTO(1, 2)));
        verify(publisher).publishOrdineEvent("in_modifica", atteso);
        verify(publisher).publishOrdineEvent("confermato", atteso);
    }

    @Test
    void confermareUnOrdineVuotoDaConflitto() throws Exception {
        mockMvc.perform(put("/ordini/{id}/conferma", ID_ORDINE))
                .andExpect(status().isConflict());

        verifyNoInteractions(publisher);
    }
}
