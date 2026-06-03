Feature: Order Fulfillment via External Shipping
  As the platform
  I want to hand confirmed orders to the external shipping company
  So that customers receive their items and can track delivery

  Background:
    Given a registered user "ada@example.com" has a confirmed and paid order "ORD-1001"
    And the External Shipping API is available

  Scenario: A confirmed order triggers the external shipping service
    When the order "ORD-1001" is submitted for fulfillment
    Then the platform should send a dispatch request to the External Shipping API with the order's items and shipping address
    And the External Shipping API should return a tracking number
    And the order "ORD-1001" should be updated to status "SHIPPED"
    And the tracking number should be associated with the order "ORD-1001"
    And the customer should be notified that the order has shipped
