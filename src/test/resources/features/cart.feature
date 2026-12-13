Feature: Shopping cart basics
  As a customer
  I want to add, merge and remove items in my cart
  So that I can see an accurate total before checking out

  Background:
    Given an empty cart

  @smoke
  Scenario: Add one item
    When the customer adds 1 "Pen" to the cart
    Then the cart contains 1 "Pen"
    And the cart subtotal is "$2.00"

  @smoke
  Scenario: Add the same item twice merges the quantity
    When the customer adds 2 "Pen" to the cart
    And the customer adds 3 "Pen" to the cart
    Then the cart contains 5 "Pen"
    And the cart subtotal is "$10.00"

  @regression
  Scenario: Remove an item from the cart
    Given the customer has added 2 "Notebook" to the cart
    When the customer removes "Notebook" from the cart
    Then the cart does not contain "Notebook"

  @smoke
  Scenario: Empty cart total is zero
    Then the cart total is "$0.00"

  @regression
  Scenario: Subtotal of mixed items
    When the customer adds these items:
      | item      | quantity |
      | Pen       | 2        |
      | Notebook  | 1        |
      | Backpack  | 1        |
    Then the cart subtotal is "$49.00"

  @regression
  Scenario: Shipping is charged below the free-shipping threshold
    When the customer adds 1 "Notebook" to the cart
    Then the cart subtotal is "$5.00"
    And the shipping cost is "$5.00"

  @regression
  Scenario: Shipping is free at or above the free-shipping threshold
    When the customer adds 1 "Headphones" to the cart
    Then the cart subtotal is "$60.00"
    And the shipping cost is "$0.00"

  @negative
  Scenario: Quantity zero is rejected
    When the customer tries to add 0 "Pen" to the cart
    Then the action fails with the error "Quantity must be at least 1"

  @negative
  Scenario: An eleventh unit of the same item is rejected
    Given the customer has added 10 "Pen" to the cart
    When the customer tries to add 1 "Pen" to the cart
    Then the action fails with the error "Cannot have more than 10 of Pen in the cart"

  @negative
  Scenario: A removed item must not reappear in the cart
    Given the customer has added 1 "Notebook" to the cart
    When the customer removes "Notebook" from the cart
    Then the cart does not contain "Notebook"
    But the cart contains 0 "Notebook"
