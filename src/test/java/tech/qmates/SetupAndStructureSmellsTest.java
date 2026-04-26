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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static tech.qmates.CartBuilder.aCart;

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
            account = new BankAccount("Alice", "IT60X054280111", 50.0);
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
            account = new BankAccount("Bob", "IT60X054280111", 100.0);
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

    // =============================================================================
    // KATA 6 — Irrelevant Setup › Fix con Test Data Builder
    //
    // Questo kata mostra come applicare il pattern Test Data Builder come fix
    // per l'Irrelevant Setup del KATA 4.
    //
    // Il problema originale: per costruire un Cart o uno User bisogna fornire
    // tutti i parametri del costruttore, anche quelli irrilevanti per il test.
    // Il risultato è un setup pieno di dettagli che distraggono dall'intenzione.
    //
    // Il Test Data Builder risolve questo introducendo valori di default
    // sensati per tutto ciò che non conta, e metodi named (with*) per
    // impostare solo ciò che è rilevante per quel test specifico.
    //
    // Il tuo compito:
    //   1. Osserva come CartBuilder e UserBuilder nascondono i dettagli
    //      irrilevanti e rendono esplicita l'intenzione del test.
    //   2. Completa UserBuilder aggiungendo i metodi mancanti: withEmail(),
    //      withRole(), e inactive() seguendo lo stesso stile.
    //   3. Scrivi un nuovo test che usi UserBuilder per verificare che
    //      un utente disattivato non possa effettuare un ordine.
    // =============================================================================
    @Nested
    class TestDataBuilderTest {

        // Esempio già risolto: mostra come il builder rende evidente
        // l'intenzione — "un carrello con almeno un item non è vuoto" —
        // senza dettagli irrilevanti come valuta o numero esatto di item.
        @Test
        void cart_shouldNotBeEmpty_whenItHasAtLeastOneItem() {
            Cart cart = aCart()
                .withItem("any-item")
                .build();

            assertFalse(cart.isEmpty());
        }

        // Esempio già risolto: anche qui il builder rende chiaro che
        // ciò che conta è che l'utente sia attivo e il carrello non vuoto.
        // Username, email, valuta e nome dell'item sono rumore: restano nei default.
        @Test
        void canPlaceOrder_shouldReturnTrue_whenUserIsActiveAndCartIsNotEmpty() {
            User user = UserBuilder.aUser()
                .build();                             // default: utente attivo
            Cart cart = aCart()
                .withItem("any-item")
                .build();

            boolean result = new OrderService().canPlaceOrder(user, cart);

            assertTrue(result);
        }

        // TODO: scrivi un test che verifichi che un utente inattivo
        //       non possa effettuare un ordine, usando UserBuilder.inactive()
    }
}

class CartBuilder {
    private String currency = "EUR";                  // default: irrilevante per la maggior parte dei test
    private final List<String> items = new ArrayList<>();

    public static CartBuilder aCart() {
        return new CartBuilder();
    }

    public CartBuilder withCurrency(String currency) {
        this.currency = currency;
        return this;
    }

    public CartBuilder withItem(String item) {
        this.items.add(item);
        return this;
    }

    public CartBuilder empty() {
        this.items.clear();
        return this;
    }

    public Cart build() {
        Cart cart = new Cart(currency);
        items.forEach(cart::addItem);
        return cart;
    }
}

class UserBuilder {
    private String username = "any-user";             // default: irrilevante
    private String email    = "user@example.com";     // default: irrilevante
    private String role     = "customer";             // default: irrilevante
    private boolean active  = true;                   // default: attivo

    public static UserBuilder aUser() {
        return new UserBuilder();
    }

    public UserBuilder withUsername(String username) {
        this.username = username;
        return this;
    }

    // TODO: aggiungi withEmail(), withRole(), inactive()

    public User build() {
        return new User(username, email, role, active);
    }
}
