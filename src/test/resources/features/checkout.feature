Feature: Cart Management and Checkout
  As a registered shopper
  I want to add items to my cart and pay for them
  So that I can complete my purchase

  Background:
    Given a registered user "ada@example.com" is logged in
    And the catalog contains "Tailored Wool Blazer" priced at 189.00 USD
    And the catalog contains "Slim-Fit Linen Shirt" priced at 59.00 USD

  Scenario: Shopper adds items to the cart and completes a successful checkout
    Given the user has added 1 x "Tailored Wool Blazer" to the cart
    And the user has added 2 x "Slim-Fit Linen Shirt" to the cart
    When the user proceeds to checkout with a valid shipping address
    And the user submits valid payment details
    And the Payment Gateway approves the payment authorization
    Then the order should be created with status "CONFIRMED"
    And the order total should be 307.00 USD
    And the cart should be emptied
    And the user should receive an order confirmation

  Scenario: Checkout is blocked when the payment is declined
    Given the user has added 1 x "Tailored Wool Blazer" to the cart
    When the user proceeds to checkout with a valid shipping address
    And the user submits payment details
    And the Payment Gateway declines the payment authorization
    Then no order should be created
    And the cart should still contain 1 x "Tailored Wool Blazer"
    And the user should see a payment declined message
