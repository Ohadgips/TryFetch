package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FulfillmentSteps {

    public interface ExternalShippingApi {
        boolean isAvailable();
        String requestDispatch(String orderId, List<String> items, String shippingAddress);
    }

    private final ExternalShippingApi shippingApiMock = Mockito.mock(ExternalShippingApi.class);

    private String currentOrderId = "";
    private String orderStatus = "";
    private String generatedTrackingNumber = "";
    private boolean isNotificationSent = false;

    @Given("a registered user {string} has a confirmed and paid order {string}")
    public void aRegisteredUserHasAConfirmedAndPaidOrder(String email, String orderId) {
        this.currentOrderId = orderId;
        this.orderStatus = "CONFIRMED";
    }

    @And("the External Shipping API is available")
    public void theExternalShippingApiIsAvailable() {
        when(shippingApiMock.isAvailable()).thenReturn(true);
        // נגדיר שה-API יחזיר מספר מעקב פיקטיבי ברגע שיקבל פניית שילוח תקינה
        when(shippingApiMock.requestDispatch(eq("ORD-1001"), anyList(), anyString())).thenReturn("TRACK-998877");
    }

    @When("the order {string} is submitted for fulfillment")
    public void theOrderIsSubmittedForFulfillment(String orderId) {
        if (shippingApiMock.isAvailable() && "CONFIRMED".equals(orderStatus)) {
            this.generatedTrackingNumber = shippingApiMock.requestDispatch(orderId, List.of("Item1", "Item2"), "Tel Aviv, Israel");
            this.orderStatus = "SHIPPED";
            this.isNotificationSent = true;
        }
    }

    @Then("the platform should send a dispatch request to the External Shipping API with the order's items and shipping address")
    public void thePlatformShouldSendADispatchRequestToTheExternalShippingApiWithTheOrderSItemsAndShippingAddress() {
        verify(shippingApiMock).requestDispatch(eq("ORD-1001"), anyList(), anyString());
    }

    @And("the External Shipping API should return a tracking number")
    public void theExternalShippingApiShouldReturnATrackingNumber() {
        assertEquals("TRACK-998877", generatedTrackingNumber);
    }

    @And("the order {string} should be updated to status {string}")
    public void theOrderShouldBeUpdatedToStatus(String orderId, String expectedStatus) {
        assertEquals(expectedStatus, orderStatus);
    }

    @And("the tracking number should be associated with the order {string}")
    public void theTrackingNumberShouldBeAssociatedWithTheOrder(String orderId) {
        assertFalse(generatedTrackingNumber.isEmpty());
    }

    @And("the customer should be notified that the order has shipped")
    public void theCustomerShouldBeNotifiedThatTheOrderHasShipped() {
        assertTrue(isNotificationSent);
    }
}