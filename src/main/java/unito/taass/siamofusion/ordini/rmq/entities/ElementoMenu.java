package unito.taass.siamofusion.ordini.rmq.entities;

import jakarta.persistence.*;

@Entity
@Table(name="elementi_menu")
public class ElementoMenu {
    public enum Tipo {cucina, bar}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tipo tipo;

    @Column(nullable = false)
    private String sezione;

    @Column(nullable = false)
    private String descrizione;

    @Column(nullable = false)
    private double prezzo;

    public ElementoMenu() {}

    public ElementoMenu(Tipo tipo, String sezione, String descrizione, double prezzo) {
        this.tipo = tipo;
        this.sezione = sezione;
        this.descrizione = descrizione;
        this.prezzo = prezzo;
    }

    public Integer getId() {
        return id;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getSezione() {
        return sezione;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public double getPrezzo() {
        return prezzo;
    }
}
