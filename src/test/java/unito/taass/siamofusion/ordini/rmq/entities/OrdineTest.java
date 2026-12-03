package unito.taass.siamofusion.ordini.rmq.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import unito.taass.siamofusion.split.infrastructure.exceptions.ConflictException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit test delle transizioni di stato di Ordine.
 * Non viene avviato Spring: non servono né DB né RabbitMQ.
 */
class OrdineTest {

    private Ordine ordine;
    private ElementoMenu acqua;
    private ElementoMenu ramen;

    @BeforeEach
    void setUp() {
        ordine = new Ordine(1);
        acqua = elemento(1, ElementoMenu.Tipo.bar, "Acqua", 2.0);
        ramen = elemento(2, ElementoMenu.Tipo.cucina, "Ramen", 14.0);
    }

    // L'id è normalmente assegnato dal DB: qui lo impostiamo a mano
    private static ElementoMenu elemento(int id, ElementoMenu.Tipo tipo,
                                         String descrizione, double prezzo) {
        ElementoMenu elemento = new ElementoMenu(tipo, "Sezione", descrizione, prezzo);
        ReflectionTestUtils.setField(elemento, "id", id);
        return elemento;
    }

    @Test
    void unNuovoOrdineENelloStatoCreato() {

        assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.creato);
    }

    @Nested
    class DaCreato {

        @Test
        void aggiungendoUnElementoPassaInModifica() {
            ordine.addElemento(acqua, 1);

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.in_modifica);
        }

        @Test
        void nonPuoEssereConfermato() {
            assertThatThrownBy(() -> ordine.conferma())
                    .isInstanceOf(ConflictException.class);
            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.creato);
        }

        @Test
        void puoEssereChiuso() {
            ordine.chiudi();

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }
    }

    @Nested
    class DaInModifica {

        @BeforeEach
        void aggiungeUnaVoce() {
            ordine.addElemento(acqua, 1);
        }

        @Test
        void confermandoPassaAConfermato() {
            ordine.conferma();

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.confermato);
        }

        @Test
        void rimuovendoLUnicaVoceTornaACreato() {
            ordine.removeElemento(acqua, 1);

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.creato);
        }

        @Test
        void restaInModificaSeRimangonoVociInSospeso() {
            ordine.addElemento(ramen, 1);

            ordine.removeElemento(ramen, 1);

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.in_modifica);
        }

        @Test
        void puoEssereChiuso() {
            ordine.chiudi();

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }
    }

    @Nested
    class DaConfermato {

        @BeforeEach
        void confermaUnaVoce() {
            ordine.addElemento(acqua, 1);
            ordine.conferma();
        }

        @Test
        void aggiungendoUnElementoTornaInModifica() {
            ordine.addElemento(ramen, 1);

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.in_modifica);
        }

        @Test
        void rimuovendoLUltimaVoceInSospesoTornaAConfermato() {
            ordine.addElemento(ramen, 1);

            ordine.removeElemento(ramen, 1);

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.confermato);
        }

        @Test
        void unaSecondaConfermaNonHaEffetto() {
            assertThat(ordine.conferma()).isEmpty();
            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.confermato);
        }

        @Test
        void puoEssereChiuso() {
            ordine.chiudi();

            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }
    }

    @Nested
    class DaChiuso {

        @BeforeEach
        void chiudeLOrdine() {
            ordine.chiudi();
        }

        @Test
        void nonSiPossonoAggiungereElementi() {
            assertThatThrownBy(() -> ordine.addElemento(acqua, 1))
                    .isInstanceOf(ConflictException.class);
            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }

        @Test
        void nonSiPossonoRimuovereElementi() {
            assertThatThrownBy(() -> ordine.removeElemento(acqua, 1))
                    .isInstanceOf(ConflictException.class);
            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }

        @Test
        void nonPuoEssereConfermato() {
            assertThatThrownBy(() -> ordine.conferma())
                    .isInstanceOf(ConflictException.class);
            assertThat(ordine.getStato()).isEqualTo(Ordine.Stato.chiuso);
        }
    }
}
