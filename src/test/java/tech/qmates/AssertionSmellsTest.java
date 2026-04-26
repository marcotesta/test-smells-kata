package tech.qmates;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AssertionSmellsTest {

    // =============================================================================
    // KATA 1 — Unclear Assertion Message
    //
    // Smell: quando il test fallisce, il messaggio di errore non comunica
    //        nulla di utile. Il framework riporta solo "expected true but was
    //        false", senza spiegare quale condizione non era soddisfatta
    //        né quale fosse il contesto.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class UnclearAssertionMessageTest {

        @Test
        void canPlaceOrder_shouldReturnTrue_whenUserIsActiveAndCartIsNotEmpty() {
            User user         = new User("alice", "alice@example.com", "customer", true);
            Cart cart         = new Cart("EUR");
            OrderService svc  = new OrderService();
            cart.addItem("Laptop");

            assertTrue(svc.canPlaceOrder(user, cart));
        }
    }

    // =============================================================================
    // KATA 2 — Assertion Roulette
    //
    // Smell: il test contiene più assertion senza messaggi descrittivi.
    //        Quando fallisce, il report indica solo il numero di riga,
    //        e non è immediato capire quale delle tre condizioni non
    //        era soddisfatta né perché.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class AssertionRouletteTest {

        @Test
        void deposit_shouldUpdateAccountCorrectly() {
            BankAccount account = new BankAccount("Bob", "IT60X054280111", 100.0);

            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
            assertFalse(account.isFrozen());
            assertEquals("Bob", account.getOwner());
        }
    }

    // =============================================================================
    // KATA 3 — Over-assertion
    //
    // Smell: il test vuole verificare che dopo aver aggiunto un item
    //        il carrello non sia vuoto. Ma asserisce anche la valuta,
    //        il numero esatto di item e il nome specifico dell'item.
    //        Qualsiasi modifica marginale al setup (es. cambiare la valuta
    //        o aggiungere un secondo item) romperà il test, anche se il
    //        comportamento rilevante è rimasto invariato.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class OverAssertionTest {

        @Test
        void cart_shouldContainItem_afterAddingIt() {
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");

            assertFalse(cart.isEmpty());
            assertEquals(1, cart.itemCount());
            assertEquals("EUR", cart.getCurrency());
            assertTrue(cart.getItems().contains("Laptop"));
        }
    }

    // =============================================================================
    // KATA 4 — Missing Assertion
    //
    // Smell: il test esercita il comportamento — congela l'account e poi
    //        tenta un deposito — ma non verifica nulla sul risultato.
    //        Passa sempre, anche se freeze() o deposit() fossero implementati
    //        in modo completamente sbagliato.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class MissingAssertionTest {

        @Test
        void deposit_shouldFail_whenAccountIsFrozen() {
            BankAccount account = new BankAccount("Carol", "IT60X054280111", 200.0);

            account.freeze();

            assertThrows(IllegalStateException.class, () -> account.deposit(50.0));
        }

        @Test
        void freeze_shouldFreezeTheAccount() {
            BankAccount account = new BankAccount("Carol", "IT60X054280111", 200.0);

            account.freeze();
        }
    }
}
