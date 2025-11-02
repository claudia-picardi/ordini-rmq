package unito.taass.siamofusion.ordini.rmq.dto;

import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;
import unito.taass.siamofusion.ordini.rmq.entities.Ordine;
import unito.taass.siamofusion.ordini.rmq.entities.VoceOrdine;

import java.util.Arrays;
import java.util.List;

public class DTOMapper {

    public static ElementoMenuDto toDto(ElementoMenu elementoMenu) {
        return new ElementoMenuDto(elementoMenu.getId(),
                elementoMenu.getDescrizione(),
                elementoMenu.getPrezzo(),
                elementoMenu.getSezione());
    }

    public static OrdineInfoDto toDtoInfo(Ordine ordine) {
        return new OrdineInfoDto(ordine.getId(),
                ordine.getTavoloId(),
                ordine.getStato().toString());
    }

    public static VoceOrdineDTO toDto(VoceOrdine voceOrdine) {
        return new VoceOrdineDTO(toDto(voceOrdine.getElemento()), voceOrdine.getNumero());
    }

    public static OrdineDetailDto toDto(Ordine ordine) {
        VoceOrdine[] voci = ordine.getVoci();
        return new OrdineDetailDto(ordine.getId(),
                ordine.getTavoloId(),
                ordine.getStato().toString(),
                Arrays.stream(voci).map(DTOMapper::toDto).toList());
    }
}
