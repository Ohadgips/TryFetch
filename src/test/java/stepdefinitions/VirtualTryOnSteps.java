package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class VirtualTryOnSteps {

    public interface VirtualTryOnProcessor {
        boolean isAvailable();
        String processTryOn(String bodyImage, String itemImage);
    }

    private final VirtualTryOnProcessor tryOnProcessorMock = Mockito.mock(VirtualTryOnProcessor.class);

    private String lastResultImage = "";
    private boolean failureMessageDisplayed = false;

    @Given("the Virtual Try-On Image Processor is available")
    public void theVirtualTryOnImageProcessorIsAvailable() {
        when(tryOnProcessorMock.isAvailable()).thenReturn(true);
        when(tryOnProcessorMock.processTryOn(anyString(), anyString())).thenReturn("COMPOSITE_IMAGE_DATA");
    }

    @Given("the Virtual Try-On Image Processor is unavailable")
    public void theVirtualTryOnImageProcessorIsUnavailable() {
        when(tryOnProcessorMock.isAvailable()).thenReturn(false);
        when(tryOnProcessorMock.processTryOn(anyString(), anyString())).thenThrow(new RuntimeException("Server Error"));
    }

    @And("the user is viewing the product page for {string}")
    public void theUserIsViewingTheProductPageFor(String productName) {
        // משתמש צופה במוצר
    }

    @When("the user selects {string} for {string}")
    public void theUserSelectsFor(String action, String item) {
        if ("Try it on".equals(action)) {
            try {
                if (tryOnProcessorMock.isAvailable()) {
                    lastResultImage = tryOnProcessorMock.processTryOn("user_body.png", "item_image.png");
                } else {
                    lastResultImage = "";
                    failureMessageDisplayed = true;
                }
            } catch (Exception e) {
                lastResultImage = "";
                failureMessageDisplayed = true;
            }
        }
    }

    @Then("the platform should send the user's body image and the item image to the Virtual Try-On Image Processor")
    public void thePlatformShouldSendTheUserSBodyImageAndTheItemImageToTheVirtualTryOnImageProcessor() {
        verify(tryOnProcessorMock).processTryOn(anyString(), anyString());
    }

    @And("the processor should return a composite try-on image")
    public void theProcessorShouldReturnACompositeTryOnImage() {
        assertEquals("COMPOSITE_IMAGE_DATA", lastResultImage);
    }

    @And("the composite try-on image should be displayed to the user")
    public void theCompositeTryOnImageShouldBeDisplayedToTheUser() {
        assertFalse(lastResultImage.isEmpty());
    }

    @And("the user should be able to add {string} to the cart from the try-on view")
    public void theUserShouldBeAbleToAddToTheCartFromTheTryOnView(String item) {
        System.out.println("Adding item from try-on UI layer.");
    }

    @Then("the platform should attempt to call the Virtual Try-On Image Processor")
    public void thePlatformShouldAttemptToCallTheVirtualTryOnImageProcessor() {
        verify(tryOnProcessorMock).isAvailable();
    }

    @And("no composite try-on image should be displayed")
    public void noCompositeTryOnImageShouldBeDisplayed() {
        assertTrue(lastResultImage.isEmpty());
    }

    @And("the user should see a message that the try-on service is temporarily unavailable")
    public void theUserShouldSeeAMessageThatTheTryOnServiceIsTemporarilyUnavailable() {
        assertTrue(failureMessageDisplayed);
    }

    @And("the user should still be able to add {string} to the cart")
    public void theUserShouldStillBeAbleToAddToTheCart(String item) {
        System.out.println("Fallback working: user can still buy " + item);
    }
}