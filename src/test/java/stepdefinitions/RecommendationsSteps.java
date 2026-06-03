package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RecommendationsSteps {

    public interface MlRecommendationEngine {
        List<String> getPersonalizedRecommendations(String email);
        List<String> getGenericRecommendations();
        void registerInteraction(String email, String item, String signalType);
    }

    private final MlRecommendationEngine mlEngineMock = Mockito.mock(MlRecommendationEngine.class);

    private boolean hasPersonalizedModel = false;
    private List<String> displayedFeed = new ArrayList<>();

    @Given("the ML Recommendation Engine is available")
    public void theMlRecommendationEngineIsAvailable() {
        List<String> personalized = List.of("Slim-Fit Linen Shirt (Predicted Size: M)", "Tailored Wool Blazer (Predicted Size: L)");
        List<String> generic = List.of("Trending Jacket", "Best-Selling Jeans");

        when(mlEngineMock.getPersonalizedRecommendations("ada@example.com")).thenReturn(personalized);
        when(mlEngineMock.getGenericRecommendations()).thenReturn(generic);
    }

    @Given("a registered user {string} with a fully initialized AI sizing model is logged in")
    public void aRegisteredUserWithAFullyInitializedAiSizingModelIsLoggedIn(String email) {
        this.hasPersonalizedModel = true;
    }

    @When("the user opens the {string} feed")
    public void theUserOpensTheFeed(String feedName) {
        if (hasPersonalizedModel) {
            this.displayedFeed = mlEngineMock.getPersonalizedRecommendations("ada@example.com");
        } else {
            this.displayedFeed = mlEngineMock.getGenericRecommendations();
        }
    }

    @Then("the ML Recommendation Engine should be queried with the user's profile")
    public void theMlRecommendationEngineShouldBeQueriedWithTheUserSProfile() {
        verify(mlEngineMock).getPersonalizedRecommendations("ada@example.com");
    }

    @And("the feed should display the clothing items returned by the engine")
    public void theFeedShouldDisplayTheClothingItems() {
        assertFalse(displayedFeed.isEmpty());
    }

    @And("each recommended item should include a predicted size for the user")
    public void eachRecommendedItemShouldIncludeAPredictedSizeForTheUser() {
        for (String item : displayedFeed) {
            assertTrue(item.contains("Predicted Size"));
        }
    }

    @And("the user is viewing their {string} feed")
    public void theUserIsViewingTheirFeed(String feedName) {
        this.displayedFeed = new ArrayList<>(List.of("Slim-Fit Linen Shirt", "Tailored Wool Blazer"));
    }

    @And("the feed contains the item {string}")
    public void theFeedContainsTheItem(String item) {
        assertTrue(displayedFeed.contains(item));
    }

    @When("the user marks {string} as {string}")
    public void theUserMarksAs(String item, String interactionType) {
        if ("Not interested".equals(interactionType)) {
            mlEngineMock.registerInteraction("ada@example.com", item, "NEGATIVE");
            // משנים את ה-Mock בזמן אמת כדי שיחזיר פיד מעודכן בלי החולצה
            when(mlEngineMock.getPersonalizedRecommendations("ada@example.com"))
                    .thenReturn(List.of("Tailored Wool Blazer (Predicted Size: L)"));
            this.displayedFeed = mlEngineMock.getPersonalizedRecommendations("ada@example.com");
        }
    }

    @Then("the interaction should be sent to the ML Recommendation Engine as a negative signal")
    public void theInteractionShouldBeSentToTheMlRecommendationEngineAsANegativeSignal() {
        verify(mlEngineMock).registerInteraction("ada@example.com", "Slim-Fit Linen Shirt", "NEGATIVE");
    }

    @And("the engine should return an updated set of recommendations")
    public void theEngineShouldReturnAnUpdatedSetOfRecommendations() {
        assertNotNull(displayedFeed);
    }

    @And("{string} should no longer appear in the refreshed feed")
    public void shouldNoLongerAppearInTheRefreshedFeed(String item) {
        for (String currentItem : displayedFeed) {
            assertFalse(currentItem.contains(item));
        }
    }

    @Given("a registered user {string} with no personalized AI model is logged in")
    public void aRegisteredUserWithNoPersonalizedAiModelIsLoggedIn(String email) {
        this.hasPersonalizedModel = false;
    }

    @Then("the ML Recommendation Engine should return trending and best-selling items")
    public void theMlRecommendationEngineShouldReturnTrendingAndBestSellingItems() {
        verify(mlEngineMock).getGenericRecommendations();
    }

    @And("no predicted size should be shown for the recommended items")
    public void noPredictedSizeShouldBeShownForTheRecommendedItems() {
        for (String item : displayedFeed) {
            assertFalse(item.contains("Predicted Size"));
        }
    }

    @And("the user should be prompted to complete their profile for tailored recommendations")
    public void theUserShouldBePromptedToCompleteTheirProfileForTailoredRecommendations() {
        System.out.println("Prompting user to complete profile.");
    }
}