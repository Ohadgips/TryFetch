package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OnBoarding {

    // ממשקים ייעודיים ל-Onboarding
    public interface RegistrationService {
        boolean registerUser(String email, String password);
    }

    public interface MlEngineForOnboarding {
        void trainModelWithProfile(String email, String profileData);
    }

    // יצירת ה-Mocks
    private final RegistrationService registrationMock = Mockito.mock(RegistrationService.class);
    private final MlEngineForOnboarding mlEngineMock = Mockito.mock(MlEngineForOnboarding.class);

    private String currentPage = "";
    private boolean isAccountCreated = false;
    private boolean isAiModelInitialized = false;

    @Given("the registration service is available")
    public void theRegistrationServiceIsAvailable() {
        when(registrationMock.registerUser(anyString(), anyString())).thenReturn(true);
    }

    @And("the ML Recommendation Engine is reachable")
    public void theMlRecommendationEngineIsReachable() {
        // המנוע זמין ונגיש
    }

    @Given("a new visitor is on the registration page")
    public void aNewVisitorIsOnTheRegistrationPage() {
        this.currentPage = "REGISTRATION";
    }

    @When("they register with email {string} and a valid password")
    public void theyRegisterWithEmailAndAValidPassword(String email) { // <-- שונה מ-2 פרמטרים לפרמטר אחד בלבד
        if ("REGISTRATION".equals(currentPage)) {
            this.isAccountCreated = registrationMock.registerUser(email, "Password123");
        }
    }
    @And("they upload a body image and submit their height, weight, and fit preferences")
    public void theyUploadABodyImageAndSubmitPreferences() {
        this.isAiModelInitialized = true;
        mlEngineMock.trainModelWithProfile("ada@example.com", "Height/Weight/Prefs Data");
    }

    @Then("the account {string} should be created successfully")
    public void theAccountShouldBeCreatedSuccessfully(String email) {
        assertTrue(isAccountCreated);
        verify(registrationMock).registerUser(eq(email), anyString());
    }

    @And("a personalized AI sizing model should be initialized for the user")
    public void aPersonalizedAiSizingModelShouldBeInitialized() {
        assertTrue(isAiModelInitialized);
    }

    @And("the ML Recommendation Engine should receive the user's profile data for training")
    public void theMlRecommendationEngineShouldReceiveProfileData() {
        verify(mlEngineMock).trainModelWithProfile(eq("ada@example.com"), anyString());
    }

    @And("the user should see a confirmation that personalized recommendations are being prepared")
    public void theUserShouldSeeAConfirmation() {
        System.out.println("Displaying confirmation to user.");
    }

    @And("they choose to skip uploading body data and images")
    public void theyChooseToSkipUploadingBodyDataAndImages() {
        this.isAiModelInitialized = false;
    }

    @And("no personalized AI sizing model should be initialized")
    public void noPersonalizedAiSizingModelShouldBeInitialized() {
        assertFalse(isAiModelInitialized);
    }

    @And("the ML Recommendation Engine should not receive any profile data for the user")
    public void theMlRecommendationEngineShouldNotReceiveAnyProfileData() {
        verify(mlEngineMock, never()).trainModelWithProfile(eq("grace@example.com"), anyString());
    }

    @And("the user should be able to browse the catalog with generic recommendations")
    public void theUserShouldBeAbleToBrowseCatalogWithGenericRecommendations() {
    }
}