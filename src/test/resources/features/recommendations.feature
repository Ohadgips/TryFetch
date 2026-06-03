Feature: Smart Personalized Recommendations
  As a registered shopper
  I want clothing recommendations tailored to my body type and preferences
  So that I can quickly discover items that are likely to fit and suit me

  Background:
    Given the ML Recommendation Engine is available

  Scenario: User with an initialized model receives personalized recommendations
    Given a registered user "ada@example.com" with a fully initialized AI sizing model is logged in
    When the user opens the "Recommended for You" feed
    Then the ML Recommendation Engine should be queried with the user's profile
    And the feed should display the clothing items returned by the engine
    And each recommended item should include a predicted size for the user

  Scenario: User interacts with a recommendation and the model is updated
    Given a registered user "ada@example.com" is logged in
    And the user is viewing their "Recommended for You" feed
    And the feed contains the item "Slim-Fit Linen Shirt"
    When the user marks "Slim-Fit Linen Shirt" as "Not interested"
    Then the interaction should be sent to the ML Recommendation Engine as a negative signal
    And the engine should return an updated set of recommendations
    And "Slim-Fit Linen Shirt" should no longer appear in the refreshed feed

  Scenario: User who skipped onboarding receives generic recommendations
    Given a registered user "grace@example.com" with no personalized AI model is logged in
    When the user opens the "Recommended for You" feed
    Then the ML Recommendation Engine should return trending and best-selling items
    And no predicted size should be shown for the recommended items
    And the user should be prompted to complete their profile for tailored recommendations
