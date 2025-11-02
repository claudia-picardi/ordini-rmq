package unito.taass.siamofusion.ordini.rmq.dto.event;

import unito.taass.siamofusion.ordini.rmq.dto.ElementoMenuDto;
import unito.taass.siamofusion.ordini.rmq.dto.VoceOrdineDTO;

import java.util.List;

public record OrdineEvent(int ordineId, int tavoloId, List<VoceOrdineDTO> vociConfermate) {
}
