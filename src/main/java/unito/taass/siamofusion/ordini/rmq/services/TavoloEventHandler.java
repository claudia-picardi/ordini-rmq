package unito.taass.siamofusion.ordini.rmq.services;

import org.springframework.stereotype.Service;
import unito.taass.siamofusion.ordini.rmq.dto.event.TavoloEvent;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;

@Service
public class TavoloEventHandler {
    private final OrdiniService ordiniService;

    public TavoloEventHandler(OrdiniService ordiniService) {
        this.ordiniService = ordiniService;
    }

    public void handle(String event, TavoloEvent payload) {
        switch(event) {
            case "occupato" -> ordiniService.creaOrdinePerTavolo(payload.tavoloId());
            case "pagato" -> {
                Ordine ordine = ordiniService.getOrdinePerTavolo(payload.tavoloId());
                ordiniService.chiudiOrdine(ordine.getId());
            }
            default -> {}
        }
    }
}

