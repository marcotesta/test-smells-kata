package tech.qmates;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ReadabilityAndNamingSmellsTest {

    // =============================================================================
    // KATA 1 — Meaningless Test Name
    //
    // Smell: i nomi dei metodi non comunicano né il comportamento testato,
    //        né il contesto, né il risultato atteso. Guardando solo i nomi
    //        non è possibile capire cosa verificano senza leggere il corpo,
    //        e un report di fallimento con "test1 FAILED" non dà nessun
    //        indizio su cosa sia andato storto.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class MeaninglessTestNameTest {

        @Test
        void test1() {
            BankAccount account = new BankAccount("Alice", "IT60X054280111", 100.0);

            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

        @Test
        void test2() {
            BankAccount account = new BankAccount("Alice", "IT60X054280111", 100.0);

            assertThrows(IllegalStateException.class, () -> account.withdraw(200.0));
        }

        @Test
        void testOk() {
            User user = new User("bob", "bob@example.com", "customer", true);
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");

            assertTrue(new OrderService().canPlaceOrder(user, cart));
        }
    }

    // =============================================================================
    // KATA 2 — Commented-out Tests
    //
    // Smell: due test sono disabilitati con un commento, senza spiegare
    //        perché. Non è chiaro se siano temporaneamente sospesi in attesa
    //        di un fix, obsoleti perché il comportamento è cambiato, o
    //        semplicemente dimenticati. Col tempo diventano rumore che
    //        nessuno osa toccare.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class CommentedOutTestsTest {

        @Test
        void deposit_shouldIncreaseBalance() {
            BankAccount account = new BankAccount("Alice", "IT60X054280111", 100.0);

            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

//        @Test
//        void withdraw_shouldDecreaseBalance() {
//            BankAccount account = new BankAccount("Alice", "IT60X054280111", 100.0);
//
//            account.withdraw(30.0);
//
//            assertEquals(70.0, account.getBalance());
//        }

//        @Test
//        void withdraw_shouldFail_whenBalanceIsInsufficient() {
//            BankAccount account = new BankAccount("Alice", "IT60X054280111", 30.0);
//
//            account.withdraw(100.0);
//        }
    }


    // =============================================================================
    // KATA 3 — Hard-coded Values
    //
    // Smell: i valori numerici e le stringhe usati nel test non comunicano
    //        nulla sulla loro intenzione. Perché 999.99? Perché 3? Perché
    //        "SAVE10"? Chi legge il test deve inferire il significato dei
    //        valori dal contesto, e una modifica a uno di essi può rompere
    //        il test in modo non ovvio.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class HardCodedValuesTest {

        @Test
        void applyDiscount_shouldReturnCorrectAmount() {
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");
            cart.addItem("Mouse");
            cart.addItem("Keyboard");

            DiscountService service = new DiscountService();
            double discount = service.apply(cart, "SAVE10");

            assertEquals(30.0, discount);
        }

        @Test
        void withdraw_shouldFail_whenAmountExceedsBalance() {
            BankAccount account = new BankAccount("Alice", "IT60X054280111", 999.99);

            assertThrows(IllegalStateException.class, () -> account.withdraw(1000.0));
        }
    }

    // =============================================================================
    // KATA 4 — Very Similar Tests
    //
    // Smell: i quattro test verificano la stessa logica — canPlaceOrder
    //        restituisce false quando l'utente è inattivo o il carrello è
    //        vuoto — variando solo i dati di ingresso. La duplicazione rende
    //        il codice verbose e difficile da mantenere: aggiungere un nuovo
    //        caso significa copiare un intero metodo.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class VerySimilarTestsTest {

        @Test
        void canPlaceOrder_shouldReturnFalse_whenUserIsInactiveAndCartIsEmpty() {
            User user = new User("alice", "alice@example.com", "customer", false);
            Cart cart = new Cart("EUR");

            assertFalse(new OrderService().canPlaceOrder(user, cart));
        }

        @Test
        void canPlaceOrder_shouldReturnFalse_whenUserIsInactiveAndCartIsNotEmpty() {
            User user = new User("bob", "bob@example.com", "customer", false);
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");

            assertFalse(new OrderService().canPlaceOrder(user, cart));
        }

        @Test
        void canPlaceOrder_shouldReturnFalse_whenUserIsActiveAndCartIsEmpty() {
            User user = new User("carol", "carol@example.com", "customer", true);
            Cart cart = new Cart("EUR");

            assertFalse(new OrderService().canPlaceOrder(user, cart));
        }

        @Test
        void canPlaceOrder_shouldReturnTrue_whenUserIsActiveAndCartIsNotEmpty() {
            User user = new User("dave", "dave@example.com", "customer", true);
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");

            assertTrue(new OrderService().canPlaceOrder(user, cart));
        }
    }

    // =============================================================================
    // KATA 5 — Verbose Test
    //
    // Smell: il test copre molti casi per verificare che deposit() aggiorni
    //        il saldo correttamente, ma diversi casi sono ridondanti: depositare
    //        10.0, poi 20.0, poi 50.0 testa sempre la stessa logica con valori
    //        diversi. Il test è lungo, difficile da leggere, e aggiunge poca
    //        copertura rispetto a un singolo caso ben scelto.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class VerboseTestTest {

        @Test
        void deposit_shouldUpdateBalance() {
            BankAccount account = new BankAccount("Alice", "IT60X054280111", 100.0);

            account.deposit(10.0);
            assertEquals(110.0, account.getBalance());

            account.deposit(20.0);
            assertEquals(130.0, account.getBalance());

            account.deposit(50.0);
            assertEquals(180.0, account.getBalance());

            account.deposit(0.01);
            assertEquals(180.01, account.getBalance(), 0.001);

            account.deposit(1000.0);
            assertEquals(1180.01, account.getBalance(), 0.001);
        }
    }
}
