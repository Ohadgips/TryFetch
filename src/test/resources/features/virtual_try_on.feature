Feature: Virtual Try-On Experience
  As a registered shopper
  I want to virtually try on a specific clothing item
  So that I can see how it looks on me before buying

  Background:
    Given a registered user "ada@example.com" is logged in
    And the user is viewing the product page for "Tailored Wool Blazer"

  Scenario: User successfully tries on a specific clothing item
    Given the Virtual Try-On Image Processor is available
    When the user selects "Try it on" for "Tailored Wool Blazer"
    Then the platform should send the user's body image and the item image to the Virtual Try-On Image Processor
    And the processor should return a composite try-on image
    And the composite try-on image should be displayed to the user
    And the user should be able to add "Tailored Wool Blazer" to the cart from the try-on view

  Scenario: Virtual try-on fails gracefully when the image processor is unavailable
    Given the Virtual Try-On Image Processor is unavailable
    When the user selects "Try it on" for "Tailored Wool Blazer"
    Then the platform should attempt to call the Virtual Try-On Image Processor
    And no composite try-on image should be displayed
    And the user should see a message that the try-on service is temporarily unavailable
    And the user should still be able to add "Tailored Wool Blazer" to the cart
