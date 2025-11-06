package unito.taass.siamofusion.ordini.rmq.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import unito.taass.siamofusion.ordini.rmq.dto.*;
import unito.taass.siamofusion.ordini.rmq.entities.*;
import unito.taass.siamofusion.ordini.rmq.requests.*;
import unito.taass.siamofusion.ordini.rmq.services.*;

import java.util.Arrays;

@RestController
@RequestMapping("/ordini")
class OrdiniController {
    OrdiniService ordiniService;

    OrdiniController(OrdiniService ordiniService) {
        this.ordiniService = ordiniService;
    }

    @GetMapping("")
    ResponseEntity<OrdineInfoDto[]> getOrdini() {
        OrdineInfoDto[] list = Arrays.stream(ordiniService.getAllOrdini())
                .map(DTOMapper::toDtoInfo).toArray(OrdineInfoDto[]::new);
        return ResponseEntity.ok(list);
    }

    @GetMapping("{id}")
    ResponseEntity<OrdineDetailDto> getOrdini(@PathVariable Integer id) {
        Ordine ordine = ordiniService.getOrdine(id);
        return ResponseEntity.ok(DTOMapper.toDto(ordine));
    }

    /* @DeleteMapping("{id}")
    ResponseEntity<OrdineDetailDto> eliminaOrdine(@PathVariable Integer id) {
        Ordine ordine = ordiniService.eliminaOrdine(id);
        return ResponseEntity.ok(DTOMapper.toDto(ordine));
    } */

    /* @PostMapping("")
    ResponseEntity<OrdineDetailDto> creaOrdine(@RequestBody OrdineCreateRequest richiesta) {
        Ordine ordine = ordiniService.creaOrdinePerTavolo(richiesta.idTavolo());
        return ResponseEntity.ok(DTOMapper.toDto(ordine));
    } */

    @GetMapping("{id}/voci")
    ResponseEntity<VoceOrdineDTO[]> getVociOrdine(@PathVariable Integer id) {
        VoceOrdineDTO[] result = Arrays.stream(ordiniService.getVoci(id))
                .map(DTOMapper::toDto)
                .toArray(VoceOrdineDTO[]::new);
        return ResponseEntity.ok(result);
    }

    @GetMapping("{id}/voci/{idElemento}")
    ResponseEntity<VoceOrdineDTO> getVociOrdine(@PathVariable Integer id,
                                                  @PathVariable Integer idElemento) {
        VoceOrdineDTO result = DTOMapper.toDto(ordiniService.getVoceOrdine(id, idElemento));
        return ResponseEntity.ok(result);
    }

    @PostMapping("{id}/voci")
    ResponseEntity<OrdineDetailDto> aggiungiVoceOrdine(@PathVariable Integer id,
                                                       @RequestBody VoceOrdineCreateRequest richiesta) {
        Ordine ordine = ordiniService.aggiungiVoceOrdine(id,
                richiesta.idElemento(),
                richiesta.numero());
        return ResponseEntity.ok(DTOMapper.toDto(ordine));
    }

    @PutMapping("{id}/conferma")
    ResponseEntity<VoceOrdineDTO[]> confermaOrdine (@PathVariable Integer id) {
        VoceOrdine[] confermate = ordiniService.confermaOrdine(id);
        VoceOrdineDTO[] result = Arrays.stream(confermate)
                .map(DTOMapper::toDto)
                .toArray(VoceOrdineDTO[]::new);
        return ResponseEntity.ok(result);
    }
}
