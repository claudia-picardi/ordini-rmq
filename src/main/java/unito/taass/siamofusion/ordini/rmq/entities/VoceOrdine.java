package unito.taass.siamofusion.ordini.rmq.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "voci_ordini")
public class VoceOrdine {
    public enum Stato {attesa, confermato}

    @EmbeddedId
    private VoceOrdineId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idElemento")
    @JoinColumn(name = "id_ordine", nullable = false)
    private ElementoMenu elemento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idOrdine")
    @JoinColumn(name = "id_elemento", nullable = false)
    @JsonIgnore
    private Ordine ordine;

    @Column(nullable = false)
    private Integer numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoceOrdine.Stato stato;

    public VoceOrdine() {}

    VoceOrdine(Ordine ordine, ElementoMenu elemento, Integer numero) {
        this.ordine = ordine;
        this.elemento = elemento;
        this.numero = numero;
        this.stato = Stato.attesa;
        this.id = new VoceOrdineId(ordine.getId(), elemento.getId());
    }

    public VoceOrdineId getId() {
        return id;
    }

    public ElementoMenu getElemento() {
        return elemento;
    }

    public int getNumero() {
        return numero;
    }

    public double getPrezzo() {
        return elemento.getPrezzo() * numero;
    }

    public Stato getStato() {
        return stato;
    }

    public int aggiungi(int numero) {
        if (this.stato != Stato.confermato)
            this.numero += numero;
        return this.numero;
    }

    public int togli(int numero) {
        if (this.stato != Stato.confermato)
            this.numero = Math.max(this.numero - numero, 0);
        return this.numero;
    }

    public void conferma() {
        this.stato = Stato.confermato;
    }
}
