# Shopping Cart — Cucumber/BDD Project

CSE482 — Automated Software Testing — Part A (Cucumber)

## Stack
Java 17, Maven, Cucumber 7 (`cucumber-java`, `cucumber-junit-platform-engine`,
`cucumber-picocontainer`), JUnit 5 (via `junit-platform-suite`).

## Project layout
```
src/main/java/shop/Cart.java              production code (business rules only)
src/test/java/shop/RunCucumberTest.java   JUnit 5 @Suite runner for Cucumber
src/test/java/shop/World.java             shared state injected by picocontainer
src/test/java/shop/steps/CartSteps.java   all step definitions
src/test/java/shop/steps/ParameterTypes.java  custom {money} Cucumber Expression type
src/test/resources/features/cart.feature          Task 1 scenarios
src/test/resources/features/cart_advanced.feature Task 2 Scenario Outline
src/test/resources/junit-platform.properties      default tag filter
```

## Setup
```
mvn -v      # confirm Java 17+, Maven installed
mvn test    # downloads dependencies on first run and executes all scenarios
```

## Running
```
mvn test                                             # default: everything except @negative
mvn test -Dcucumber.filter.tags="@smoke"             # only smoke scenarios
mvn test -Dcucumber.filter.tags="@regression"         # only regression scenarios
mvn test -Dcucumber.filter.tags="@negative"           # only negative scenarios
mvn test -Dcucumber.filter.tags="not @negative"       # everything except negative (same as default)
```

## Reports
After `mvn test`, open:
- `target/cucumber-report.html` — human-readable HTML report (commit this file)
- `target/cucumber-report.json` — machine-readable JSON report

## Business rules implemented (`Cart.java`)
- Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60.
- Max 10 units of any single item (`"Cannot have more than 10 of <item> in the cart"`).
- Quantity must be ≥ 1 when adding (`"Quantity must be at least 1"`).
- Adding an already-present item increases its quantity.
- `SAVE10`: 10% off any subtotal. `SAVE20`: 20% off only when subtotal ≥ $100.
  Any other code: `"Invalid code"`.
- Shipping: $5, free once the **discounted** subtotal is ≥ $50. An empty cart
  has $0 shipping (nothing to ship) even though $0 < $50 — this edge case was
  caught and fixed during testing; see commit history / notes below.

## Design notes
- `World` holds the shared `Cart` and any caught `Exception` for the scenario;
  it's injected into `CartSteps` by `cucumber-picocontainer`, so step classes
  never rely on static state.
- Negative-path steps (`tries to add`, `applies discount code`) catch the
  exception into `World` instead of letting it propagate, so `Then` steps can
  assert on the exact error message.
- The `{money}` custom Cucumber Expression type (see `ParameterTypes.java`)
  parses `"$12.50"`-style literals straight into `Double`, used across
  several `Then`/`Given` steps.
- `buildCartForSubtotal(...)` in `CartSteps` is test-fixture logic (picks a
  combination of catalogue items that sums to an exact target subtotal for
  the Scenario Outline); it intentionally lives in the test code, not in
  `Cart.java`, per the "keep business logic out of step classes" rule.
