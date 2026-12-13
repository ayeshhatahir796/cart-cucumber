Feature: Discount codes and shipping thresholds
  As a customer
  I want discount codes applied correctly
  So that my final total reflects the right discount and shipping rule

  Background:
    Given an empty cart

  @regression
  Scenario Outline: Discount codes and the $50 free-shipping boundary
    Given the cart subtotal before any discount is "<subtotal>"
    When the customer applies discount code "<code>"
    Then the outcome is "<expectedOutcome>" with shipping "<expectedShipping>"

    Examples:
      | subtotal | code     | expectedOutcome | expectedShipping |
      | $20.00   | SAVE10   | $18.00           | $5.00             |
      | $60.00   | SAVE10   | $54.00           | $0.00             |
      | $99.00   | SAVE20   | $99.00           | $0.00             |
      | $100.00  | SAVE20   | $80.00           | $0.00             |
      | $45.00   | SAVE10   | $40.50           | $5.00             |
      | $50.00   | BADCODE  | Invalid code     | N/A               |
