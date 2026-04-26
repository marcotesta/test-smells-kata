package tech.qmates;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DependenciesAndIsolationSmellTest {

    // =============================================================================
    // KATA 1 — Test Interdependence
    //
    // Smell: i tre test condividono un UserRepository statico e dipendono
    //        dall'ordine di esecuzione. Il primo salva un utente, il secondo
    //        lo recupera, il terzo verifica il conteggio. Se il framework
    //        li eseguisse in ordine diverso — cosa non garantita — fallirebbero.
    //        Inoltre, lo stato accumulato da un test inquina i successivi.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class TestInterdependenceTest {

        private static final UserRepository repository = new UserRepository();

        @Test
        void step1_save_shouldPersistUser() {
            User user = new User("alice", "alice@example.com", "customer", true);

            repository.save(user);

            assertNotNull(repository.findByUsername("alice"));
        }

        @Test
        void step2_findByUsername_shouldReturnSavedUser() {
            User found = repository.findByUsername("alice");

            assertNotNull(found);
            assertEquals("alice", found.getUsername());
        }

        @Test
        void step3_count_shouldReflectNumberOfSavedUsers() {
            assertEquals(1, repository.count());
        }
    }

    // =============================================================================
    // KATA 2 — Eager Test
    //
    // Smell: il test verifica troppi comportamenti contemporaneamente:
    //        che l'utente venga salvato, che sia recuperabile per username,
    //        che sia attivo, e che il conteggio nel repository sia corretto.
    //        Quando fallisce, non è chiaro quale dei quattro comportamenti
    //        sia rotto, e ogni modifica al dominio può far fallire il test
    //        per ragioni non correlate all'intenzione originale.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class EagerTestTest {

        @Test
        void save_shouldPersistUserCorrectly() {
            UserRepository repository = new UserRepository();
            User user = new User("bob", "bob@example.com", "admin", true);

            repository.save(user);

            assertNotNull(repository.findByUsername("bob"));
            assertEquals("bob", repository.findByUsername("bob").getUsername());
            assertTrue(repository.findByUsername("bob").isActive());
            assertEquals(1, repository.count());
        }
    }

    // =============================================================================
    // KATA 3 — Mystery Guest
    //
    // Smell: il test legge il coupon da una variabile d'ambiente e carica
    //        i dati del carrello da un file esterno. Chi legge il test non
    //        può capirne il comportamento senza conoscere il contenuto del
    //        file e il valore della variabile d'ambiente. Se l'ambiente
    //        cambia o il file non esiste, il test fallisce per ragioni
    //        esterne alla logica testata.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class MysteryGuestTest {

        @Test
        void applyDiscount_shouldReturnCorrectAmount() throws Exception {
            // Il coupon viene letto dall'ambiente
            String coupon = System.getenv("DISCOUNT_COUPON");

            // I dati del carrello vengono caricati da file
            // Il file deve esistere in src/test/resources/cart.txt
            Path cartFile = Path.of(getClass().getResource("/cart.txt").toURI());
            List<String> lines = Files.readAllLines(cartFile);
            Cart cart = new Cart("EUR");
            lines.forEach(cart::addItem);

            DiscountService service = new DiscountService();
            double discount = service.apply(cart, coupon);

            assertTrue(discount > 0);
        }
    }

    // =============================================================================
    // KATA 4 — Inappropriate Sharing
    //
    // Smell: cart e user sono istanze condivise tra i due test tramite
    //        campi di istanza della classe, ma vengono modificati durante
    //        l'esecuzione. Il primo test aggiunge un item al carrello;
    //        se il secondo test venisse eseguito dopo, partirebbe con uno
    //        stato del carrello già alterato. L'ordine di esecuzione dei
    //        test non è garantito, e JUnit può anche parallelizzarli.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class InappropriateSharingTest {

        private final Cart cart = new Cart("EUR");
        private final User user = new User("carol", "carol@example.com", "customer", true);
        private final OrderService orderService = new OrderService();

        @Test
        void canPlaceOrder_shouldReturnTrue_whenCartHasItems() {
            cart.addItem("Laptop");

            assertTrue(orderService.canPlaceOrder(user, cart));
        }

        @Test
        void canPlaceOrder_shouldReturnFalse_whenCartIsEmpty() {
            assertFalse(orderService.canPlaceOrder(user, cart));
        }
    }
}
