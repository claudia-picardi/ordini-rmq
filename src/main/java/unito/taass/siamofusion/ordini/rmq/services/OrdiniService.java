package unito.taass.siamofusion.ordini.rmq.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unito.taass.siamofusion.split.infrastructure.exceptions.ConflictException;
import unito.taass.siamofusion.split.infrastructure.exceptions.NotFoundException;
import unito.taass.siamofusion.ordini.rmq.dto.DTOMapper;
import unito.taass.siamofusion.ordini.rmq.dto.VoceOrdineDTO;
import unito.taass.siamofusion.ordini.rmq.dto.event.OrdineEvent;
import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;
import unito.taass.siamofusion.ordini.rmq.entities.VoceOrdine;
import unito.taass.siamofusion.ordini.rmq.messaging.OrdineEventPublisher;
import unito.taass.siamofusion.ordini.rmq.repositories.OrdiniRepo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class OrdiniService {
    private final MenuService menuService;
    private final OrdiniRepo ordiniRepo;
    private final OrdineEventPublisher ordinePublisher;

    OrdiniService(MenuService menuService,
                  OrdiniRepo ordiniRepo,
                  OrdineEventPublisher ordinePublisher) {
        this.menuService = menuService;
        this.ordiniRepo = ordiniRepo;
        this.ordinePublisher = ordinePublisher;
    }

    @Transactional
    public Ordine getOrdine(int id) {
        return ordiniRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Ordine " + id + " non trovato"));
    }

    @Transactional
    public Ordine getOrdinePerTavolo(int tavoloId) {
        // TODO-DONE: ordine APERTO per tavolo
        return ordiniRepo.findByTavoloIdAndStatoNot(tavoloId, Ordine.Stato.chiuso)
                .orElseThrow(() -> new NotFoundException("Ordine non trovato per il tavolo " + tavoloId));
    }

    @Transactional
    public Ordine[] getAllOrdini() {
        return ordiniRepo.findAll().toArray(new Ordine[0]);
    }

    @Transactional
    public Ordine creaOrdinePerTavolo(int idTavolo) {
        boolean exists = ordiniRepo.existsByTavoloIdAndStatoNot(idTavolo,
                Ordine.Stato.chiuso);
        if (exists)
            throw new ConflictException("Esiste già un ordine aperto per il tavolo " +
                    idTavolo);
        Ordine ordine = new Ordine(idTavolo);
        ordine = ordiniRepo.save(ordine);
        OrdineEvent event = new OrdineEvent(ordine.getId(),
                idTavolo,
                new ArrayList<>());
        ordinePublisher.publishOrdineEvent(ordine.getStato().toString(),
                event);
        // tavoliClient.assegnaOrdine(ordine.getTavoloId(), ordine.getId());
        return ordine;
    }

    @Transactional
    public Ordine aggiungiVoceOrdine(int idOrdine, int idElemento, int numero) {
        Ordine ordine = getOrdine(idOrdine);
        ElementoMenu elem = menuService.getElementoMenu(idElemento);
        VoceOrdine aggiunta = ordine.addElemento(elem, numero);
        if (ordine.getStato() == Ordine.Stato.in_modifica) {
            OrdineEvent event = new OrdineEvent(ordine.getId(),
                    ordine.getTavoloId(),
                    new ArrayList<>(List.of(DTOMapper.toDto(aggiunta))));

            ordinePublisher.publishOrdineEvent(ordine.getStato().toString(),
                    event);
        }
        return ordine;
    }

    /* @Transactional
    public Ordine eliminaOrdine(int idOrdine) {
        Ordine ordine = getOrdine(idOrdine);
        ordiniRepo.delete(ordine);
        return ordine;
    } */

    @Transactional
    public VoceOrdine[] getVoci(int idOrdine) {
        Ordine ordine = getOrdine(idOrdine);
        return ordine.getVoci();
    }

    @Transactional
    public VoceOrdine getVoceOrdine(int idOrdine, int idElemento) {
        Ordine ordine = getOrdine(idOrdine);
        VoceOrdine voce = ordine.getVoce(idElemento);
        if (voce == null)
            throw new NotFoundException("L'ordine " + idOrdine +
                    " non ha una voce per l'elemento del menu " +  idElemento);
        return voce;
    }

    @Transactional
    public Ordine chiudiOrdine(int idOrdine) {
        Ordine ordine = getOrdine(idOrdine);
        Ordine.Stato precedente = ordine.getStato();
        ordine.chiudi();
        if (ordine.getStato() != precedente) {
        OrdineEvent event = new OrdineEvent(ordine.getId(),
                ordine.getTavoloId(),
                new ArrayList<>());
        ordinePublisher.publishOrdineEvent(ordine.getStato().toString(),
                event);
        }
        return ordine;
    }

    @Transactional
    public Ordine chiudiOrdinePerTavolo(int idTavolo) {
        Ordine ordine = this.getOrdinePerTavolo(idTavolo);
        return this.chiudiOrdine(ordine.getId());
    }

    @Transactional
    public VoceOrdine[] confermaOrdine(int idOrdine) {
        Ordine ordine = getOrdine(idOrdine);
        VoceOrdine[] nuoveVoci = ordine.conferma();
        if (nuoveVoci.length > 0) {
            OrdineEvent event = new OrdineEvent(ordine.getId(),
                    ordine.getTavoloId(),
                    Arrays.stream(nuoveVoci)
                            .map(DTOMapper::toDto)
                            .toList());
            ordinePublisher.publishOrdineEvent(ordine.getStato().toString(),
                            event);
        }
        return ordine.conferma();
    }
}
