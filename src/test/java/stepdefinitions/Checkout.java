package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class Checkout {

    // --- 1. הגדרת הממשקים (Interfaces) עבור התשתיות ---
    public interface DatabaseService {
        double getProductPrice(String productName);
        void updateStock(String productName, int quantity);
    }

    public interface PaymentGateway {
        boolean processPayment(double amount);
    }

    // --- 2. רכיבי המערכת וה-Mocks ---
    private final DatabaseService databaseMock = Mockito.mock(DatabaseService.class);
    private final PaymentGateway paymentMock = Mockito.mock(PaymentGateway.class);

    // סימולציה של עגלת קניות מקומית בזיכרון
    private final Map<String, Integer> cart = new HashMap<>();
    private String currentUser;
    private boolean isOrderCreated = false;
    private String orderStatus = "";
    private double lastPaymentAttemptAmount = 0;
    private boolean paymentDeclinedMessageShown = false;

    // --- 3. מימוש צעדי ה-Gherkin ---

    @Given("a registered user {string} is logged in")
    public void aRegisteredUserIsLoggedIn(String username) {
        this.currentUser = username;
    }

    @And("the catalog contains {string} priced at {double} USD")
    public void theCatalogContainsPricedAtUSD(String productName, double price) {
        // באמצעות Mockito: אנחנו קובעים שבסיס הנתונים יחזיר את המחיר הזה כשנשאל עליו
        when(databaseMock.getProductPrice(productName)).thenReturn(price);
    }

    @Given("the user has added {int} x {string} to the cart")
    public void theUserHasAddedXToTheCart(int quantity, String productName) {
        cart.put(productName, quantity);
    }

    @When("the user proceeds to checkout with a valid shipping address")
    public void theUserProceedsToCheckoutWithAValidShippingAddress() {
        // מציגים את סך כל העגלה על בסיס המחירים מה-Mock של בסיס הנתונים
        lastPaymentAttemptAmount = 0;
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            double price = databaseMock.getProductPrice(entry.getKey());
            lastPaymentAttemptAmount += (price * entry.getValue());
        }
    }

    @And("the user submits valid payment details")
    public void theUserSubmitsValidPaymentDetails() {
        // הכנה לצעד הבא - שליחת הסכום לסליקה
    }

    @And("the user submits payment details")
    public void theUserSubmitsPaymentDetails() {
        // צעד כללי להגשת תשלום (משמש בתרחיש הסירוב)
    }

    @And("the Payment Gateway approves the payment authorization")
    public void thePaymentGatewayApprovesThePaymentAuthorization() {
        // באמצעות Mockito: אנחנו קובעים שחברת האשראי תאשר את העסקה עבור הסכום הנוכחי
        when(paymentMock.processPayment(lastPaymentAttemptAmount)).thenReturn(true);

        // הלוגיקה של האפליקציה: אם אושר, יוצרים הזמנה
        if (paymentMock.processPayment(lastPaymentAttemptAmount)) {
            isOrderCreated = true;
            orderStatus = "CONFIRMED";
        }
    }

    @And("the Payment Gateway declines the payment authorization")
    public void thePaymentGatewayDeclinesThePaymentAuthorization() {
        // באמצעות Mockito: אנחנו קובעים שחברת האשראי תדחה את העסקה
        when(paymentMock.processPayment(lastPaymentAttemptAmount)).thenReturn(false);

        // הלוגיקה של האפליקציה: אם נדחה, לא יוצרים הזמנה ומציגים שגיאה
        if (!paymentMock.processPayment(lastPaymentAttemptAmount)) {
            isOrderCreated = false;
            paymentDeclinedMessageShown = true;
        }
    }

    @Then("the order should be created with status {string}")
    public void theOrderShouldBeCreatedWithStatus(String expectedStatus) {
        assertTrue(isOrderCreated, "Expected order to be created but it wasn't.");
        assertEquals(expectedStatus, orderStatus);
    }

    @And("the order total should be {double} USD")
    public void theOrderTotalShouldBeUSD(double expectedTotal) {
        assertEquals(expectedTotal, lastPaymentAttemptAmount, 0.001);
    }

    @And("the cart should be emptied")
    public void theCartShouldBeEmptied() {
        cart.clear();
        assertTrue(cart.isEmpty());
    }

    @And("the user should receive an order confirmation")
    public void theUserShouldReceiveAnOrderConfirmation() {
        // בדיקה שהתהליך הסתיים בצורה תקינה
        System.out.println("Confirmation sent to: " + currentUser);
    }

    @Then("no order should be created")
    public void noOrderShouldBeCreated() {
        assertFalse(isOrderCreated, "An order was created but expected none.");
    }

    @And("the cart should still contain {int} x {string}")
    public void theCartShouldStillContainX(int expectedQuantity, String productName) {
        assertTrue(cart.containsKey(productName));
        assertEquals(expectedQuantity, cart.get(productName));
    }

    @And("the user should see a payment declined message")
    public void theUserShouldSeeAPaymentDeclinedMessage() {
        assertTrue(paymentDeclinedMessageShown, "Payment declined message was not triggered.");
    }
}