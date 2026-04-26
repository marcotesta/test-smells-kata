// =============================================================================
// KATA: Test Smells — Setup & Struttura
//
// Ogni test qui sotto contiene uno smell. Il tuo compito è:
//   1. Identificare lo smell
//   2. Capire perché è un problema
//   3. Applicare il fix
//
// Il codice di produzione è corretto e non va modificato.
// Devi intervenire solo sui test.
// =============================================================================

package tech.qmates;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SetupAndStructureSmellsTest {

    // =============================================================================
    // KATA 1 — Hidden Setup
    //
    // Smell: il setup rilevante per il test è nascosto nel @BeforeEach.
    //        Leggendo solo il corpo del test non si capisce in che stato
    //        si trova l'account, né perché il prelievo dovrebbe fallire.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class HiddenSetupTest {

        private BankAccount account;

        @BeforeEach
        void setUp() {
            account = new BankAccount("Alice", 50.0);
        }

        @Test
        void withdraw_shouldFail_whenBalanceIsInsufficient() {
            assertThrows(IllegalStateException.class, () -> account.withdraw(100.0));
        }
    }

    // =============================================================================
    // KATA 2 — Unclear / Undefined Setup Details
    //
    // Smell: il setup crea un utente, ma i valori scelti non comunicano
    //        nulla sull'intenzione del test. Perché "xyz"? Perché "a@b.com"?
    //        Non è chiaro quale caratteristica dell'utente è rilevante.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class UnclearSetupTest {

        @Test
        void deactivate_shouldMakeUserInactive() {
            User user = new User("xyz", "a@b.com", "admin", true);

            user.deactivate();

            assertFalse(user.isActive());
        }
    }

    // =============================================================================
    // KATA 3 — Excessive Setup
    //
    // Smell: il setup è lungo e rumoroso. Per capire cosa viene testato
    //        bisogna leggere ogni riga e chiedersi cosa sia rilevante.
    //        L'intenzione — verificare che un utente attivo con carrello
    //        non vuoto possa fare un ordine — è sepolta nel dettaglio.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class ExcessiveSetupTest {

        @Test
        void canPlaceOrder_shouldReturnTrue_whenUserIsActiveAndCartIsNotEmpty() {
            String username = "mario";
            String email = "mario@example.com";
            String role = "customer";
            boolean active = true;
            User user = new User(username, email, role, active);

            String currency = "EUR";
            Cart cart = new Cart(currency);
            String item1 = "Laptop";
            String item2 = "Mouse";
            String item3 = "Keyboard";
            cart.addItem(item1);
            cart.addItem(item2);
            cart.addItem(item3);

            OrderService service = new OrderService();

            boolean result = service.canPlaceOrder(user, cart);

            assertTrue(result);
        }
    }

    // =============================================================================
    // KATA 4 — Irrelevant Setup
    //
    // Smell: vengono costruiti tre item e aggiunti al carrello, ma il test
    //        verifica solo che il carrello non sia vuoto. Il numero di item,
    //        i loro nomi e la valuta sono irrilevanti e distraggono.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class IrrelevantSetupTest {

        @Test
        void cart_shouldNotBeEmpty_afterAddingItems() {
            Cart cart = new Cart("EUR");
            cart.addItem("Laptop");
            cart.addItem("Mouse");
            cart.addItem("Keyboard");

            assertFalse(cart.isEmpty());
        }
    }

    // =============================================================================
    // KATA 5 — Shared Mutable Fixture
    //
    // Smell: i tre test condividono la stessa istanza di BankAccount
    //        inizializzata una volta sola nel @BeforeAll. Ogni test modifica
    //        lo stato dell'account, quindi l'ordine di esecuzione influenza
    //        i risultati: i test non sono indipendenti.
    //
    // Fix: ?
    // =============================================================================
    @Nested
    class SharedMutableFixtureTest {

        private static BankAccount account;

        @BeforeAll
        static void setUp() {
            account = new BankAccount("Bob", 100.0);
        }

        @Test
        void deposit_shouldIncreaseBalance() {
            account.deposit(50.0);
            assertEquals(150.0, account.getBalance());
        }

        @Test
        void withdraw_shouldDecreaseBalance() {
            account.withdraw(30.0);
            assertEquals(70.0, account.getBalance());
        }

        @Test
        void balance_shouldBeInitialValue_whenNoOperationsAreDone() {
            assertEquals(100.0, account.getBalance());
        }
    }
}