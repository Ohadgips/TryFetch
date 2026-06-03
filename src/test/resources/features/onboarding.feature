Feature: User Onboarding and AI Model Initialization
  As a new visitor to the smart clothing platform
  I want to register an account and optionally share my body data
  So that I can either start shopping right away or unlock a personalized AI sizing model

  Background:
    Given the registration service is available
    And the ML Recommendation Engine is reachable

  Scenario: New user registers and provides optional data to initialize their AI model
    Given a new visitor is on the registration page
    When they register with email "ada@example.com" and a valid password
    And they upload a body image and submit their height, weight, and fit preferences
    Then the account "ada@example.com" should be created successfully
    And a personalized AI sizing model should be initialized for the user
    And the ML Recommendation Engine should receive the user's profile data for training
    And the user should see a confirmation that personalized recommendations are being prepared

  Scenario: New user registers but skips the optional model data
    Given a new visitor is on the registration page
    When they register with email "grace@example.com" and a valid password
    And they choose to skip uploading body data and images
    Then the account "grace@example.com" should be created successfully
    And no personalized AI sizing model should be initialized
    And the ML Recommendation Engine should not receive any profile data for the user
    And the user should be able to browse the catalog with generic recommendations
