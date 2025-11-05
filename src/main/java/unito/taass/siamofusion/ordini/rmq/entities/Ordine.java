package unito.taass.siamofusion.ordini.rmq.entities;

import jakarta.persistence.*;
import unito.taass.siamofusion.infrastructure.error.BusinessLogicException;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordini")
public class Ordine {
    public enum Stato {creato, in_modifica, confermato, chiuso}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private Integer tavoloId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Ordine.Stato stato;

    @OneToMany(mappedBy = "ordine",
            cascade = CascadeType.ALL,
            orphanRemoval = true, fetch =
            FetchType.LAZY)
    private final List<VoceOrdine> voci =  new ArrayList<>();

    public Ordine() {}

    public Ordine(Integer tavoloId) {
        this.tavoloId = tavoloId;
        this.stato = Stato.creato;
    }

    public Integer getId() {
        return id;
    }

    public Integer getTavoloId() {
        return tavoloId;
    }

    public VoceOrdine[] getVoci() {
        return voci.toArray(new VoceOrdine[0]);
    }

    public VoceOrdine getVoce(Integer idElemento) {
        return voci.stream()
                .filter(v -> v.getId().getIdElemento().equals(idElemento))
                .findFirst().orElse(null);
    }

    public Stato getStato() {
        return stato;
    }

    public VoceOrdine addElemento(ElementoMenu elemento, int numero) {
        if (this.stato == Stato.chiuso)
            throw new BusinessLogicException("L'ordine " + this.id +
                    " è chiuso. Non è possibile aggiungere voci.");

        // verifica se c'è una voce "in attesa" per lo stesso elemento
        VoceOrdine voceOrdine = null;
        for (VoceOrdine v : voci) {
            if (v.getElemento().getId().equals(elemento.getId()) &&
            v.getStato().equals(VoceOrdine.Stato.in_sospeso)) {
                voceOrdine = v;
            }
        }
        if (voceOrdine == null) {
            // significa che non ci sono voci in attesa per quello stesso elemento
            voceOrdine = new VoceOrdine(this, elemento, numero);
            voci.add(voceOrdine);
        } else {
            voceOrdine.aggiungi(numero);
        }

        // in ogni caso l'ordine diventa "in attesa"
        this.stato = Stato.in_modifica;
        return voceOrdine;
    }

    public VoceOrdine removeElemento(ElementoMenu elemento, int numero) {
        if (this.stato == Stato.chiuso)
            throw new BusinessLogicException("L'ordine " + this.id +
                    " è chiuso. Non è possibile rimuovere voci.");
        VoceOrdine voceOrdine = null;

        // verifica se c'è una voce "in attesa" per l'elemento in questione.
        // già che c'è conta gli elementi "in attesa"
        int attesa = 0;
        for (VoceOrdine v : voci) {
            if (v.getStato().equals(VoceOrdine.Stato.in_sospeso)) {
                attesa++;
            }
            if (v.getElemento().getId().equals(elemento.getId())) {
                voceOrdine = v;
            }
        }
        if (voceOrdine != null && voceOrdine.getStato().equals(VoceOrdine.Stato.in_sospeso)) {
            voceOrdine.togli(numero);
            if (voceOrdine.getNumero() == 0) {
                voci.remove(voceOrdine);
                // è possibile che questo riporti l'ordine nel suo stato precedente,
                // "creato" (0 voci totali), "confermato" (> 0 voci totali, 0 voci "in attesa")
                if (voci.isEmpty()) {
                    this.stato = Stato.creato;
                } else if (attesa == 1){
                    this.stato = Stato.confermato;
                }
            }
        } else if (voceOrdine != null) {
            throw new BusinessLogicException("L'ordine dell'elemento specificato " +
                    "è già confermato. Impossibile eliminare.");
        }
        return voceOrdine;
    }

    public double totale() {
        double somma = 0;
        for (VoceOrdine v : voci) {
            somma += v.getPrezzo();
        }
        return somma;
    }

    public void chiudi() {
        // eventuali voci in attesa di conferma vengono eliminate
        List<VoceOrdine> inAttesa = this.voci.stream().filter(v ->
                v.getStato().equals(VoceOrdine.Stato.in_sospeso))
                .toList();

        for (VoceOrdine v : inAttesa) {
            this.voci.remove(v);
        }

        this.stato = Stato.chiuso;
    }

    public VoceOrdine[] conferma() {
        // se l'ordine è già confermato (ossia non ha voci
        // in attesa) la conferma non ha effetto+
        if (this.stato == Stato.confermato)
            return new VoceOrdine[0];

        // se l'ordine è vuoto o chiuso
        // non lo si può confermare
        if (this.stato.equals(Stato.creato) || this.stato.equals(Stato.chiuso)) {
            throw new BusinessLogicException("L'ordine " + this.id +
                    " è in stato " + this.stato + ". Non può " +
                    "essere confermato.");
        }

        // le voci in attesa vengono confermate e restituite
        List<VoceOrdine> inAttesa = this.voci.stream().filter(v ->
                        v.getStato().equals(VoceOrdine.Stato.in_sospeso))
                .toList();

        for (VoceOrdine v : inAttesa) {
            v.conferma();
        }
        this.stato = Stato.confermato;
        return inAttesa.toArray(new VoceOrdine[0]);
    }
}
