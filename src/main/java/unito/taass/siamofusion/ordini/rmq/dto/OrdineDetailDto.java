package unito.taass.siamofusion.ordini.rmq.dto;

import java.util.List;

public record OrdineDetailDto(int id, int tavoloId, String stato, List<VoceOrdineDTO> voci) {
}
