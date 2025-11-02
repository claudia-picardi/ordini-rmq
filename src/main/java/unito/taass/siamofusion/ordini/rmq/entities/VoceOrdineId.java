package unito.taass.siamofusion.ordini.rmq.entities;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
@Access(AccessType.FIELD)
public class VoceOrdineId {
    @Column(name="id_ordine")
    private Integer idOrdine;

    @Column(name="id_elemento")
    private Integer idElemento;

    public VoceOrdineId(Integer idOrdine, Integer idElemento) {
        this.idOrdine = idOrdine;
        this.idElemento = idElemento;
    }

    public VoceOrdineId() {}

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;                // same reference
        if (!(obj instanceof VoceOrdineId otherId)) return false; // correct type check + cast
        return idOrdine.equals(otherId.idOrdine) && idElemento.equals(otherId.idElemento);
    }

    @Override
    public int hashCode(){
        return Objects.hash(idOrdine, idElemento);
    }

    public Integer getIdOrdine() { return idOrdine; }
    public Integer getIdElemento() { return idElemento; }

    public void setIdOrdine(Integer idOrdine) {
        this.idOrdine = idOrdine;
    }

    public void setIdElemento(Integer idElemento) {
        this.idElemento = idElemento;
    }
}
