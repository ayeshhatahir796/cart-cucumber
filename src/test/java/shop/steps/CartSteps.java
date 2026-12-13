package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;
import shop.World;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions for cart.feature and cart_advanced.feature.
 *
 * All business logic lives in Cart.java; this class only wires Gherkin text
 * to Cart calls and makes assertions (Task 1D requirement: "keep business
 * logic out of the step classes").
 */
public class CartSteps {

    private final World world;

    // cucumber-picocontainer injects the same World instance that is shared
    // with every other step class for this scenario (Task 2G).
    public CartSteps(World world) {
        this.world = world;
    }

    @Before
    public void setUp() {
        world.setCart(new Cart());
        world.setCaughtException(null);
    }

    @After
    public void tearDown() {
        // Nothing to release for an in-memory cart, but this is where you'd
        // close a browser/db connection in a real suite.
        world.setCart(null);
    }

    @AfterStep
    public void logFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Step failed. Caught exception at failure time: "
                    + world.getCaughtException());
        }
    }

    private Cart cart() {
        return world.getCart();
    }

    // ---------- Given ----------

    @Given("an empty cart")
    public void an_empty_cart() {
        // @Before already gives us a fresh cart; nothing else to do.
        assertNotNull(cart());
    }

    @Given("the customer has added {int} {string} to the cart")
    public void given_customer_has_added(int quantity, String item) {
        cart().addItem(item, quantity);
    }

    @Given("the cart subtotal before any discount is \"{money}\"")
    public void given_cart_subtotal_before_discount(Double target) {
        buildCartForSubtotal(target);
    }

    // ---------- When ----------

    @When("the customer adds {int} {string} to the cart")
    public void when_customer_adds(int quantity, String item) {
        cart().addItem(item, quantity);
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void when_customer_tries_to_add(int quantity, String item) {
        try {
            cart().addItem(item, quantity);
        } catch (Exception e) {
            world.setCaughtException(e);
        }
    }

    @When("the customer removes {string} from the cart")
    public void when_customer_removes(String item) {
        cart().removeItem(item);
    }

    @When("the customer adds these items:")
    public void when_customer_adds_these_items(DataTable table) {
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            cart().addItem(row.get("item"), Integer.parseInt(row.get("quantity")));
        }
    }

    @When("the customer applies discount code {string}")
    public void when_customer_applies_discount_code(String code) {
        try {
            cart().applyDiscountCode(code);
        } catch (Exception e) {
            world.setCaughtException(e);
        }
    }

    // ---------- Then ----------

    @Then("the cart contains {int} {string}")
    public void then_cart_contains(int expectedQuantity, String item) {
        assertEquals(expectedQuantity, cart().getQuantity(item));
    }

    @Then("the cart does not contain {string}")
    public void then_cart_does_not_contain(String item) {
        assertFalse(cart().contains(item));
    }

    @Then("the cart subtotal is \"{money}\"")
    public void then_cart_subtotal_is(Double expected) {
        assertEquals(expected, cart().getSubtotal(), 0.001);
    }

    @Then("the cart total is \"{money}\"")
    public void then_cart_total_is(Double expected) {
        assertEquals(expected, cart().getTotal(), 0.001);
    }

    @Then("the shipping cost is \"{money}\"")
    public void then_shipping_cost_is(Double expected) {
        assertEquals(expected, cart().getShipping(), 0.001);
    }

    @Then("the action fails with the error {string}")
    public void then_action_fails_with_error(String expectedMessage) {
        assertNotNull(world.getCaughtException(), "Expected an exception but none was thrown");
        assertEquals(expectedMessage, world.getCaughtException().getMessage());
    }

    @Then("the outcome is {string} with shipping {string}")
    public void then_outcome_with_shipping(String expectedOutcome, String expectedShipping) {
        if ("Invalid code".equals(expectedOutcome)) {
            assertNotNull(world.getCaughtException(), "Expected the discount code to be rejected");
            assertEquals("Invalid code", world.getCaughtException().getMessage());
        } else {
            assertNull(world.getCaughtException(), "Did not expect the discount code to be rejected");
            double expectedDiscounted = Double.parseDouble(expectedOutcome.replace("$", ""));
            assertEquals(expectedDiscounted, cart().getDiscountedSubtotal(), 0.001);
            double expectedShippingValue = Double.parseDouble(expectedShipping.replace("$", ""));
            assertEquals(expectedShippingValue, cart().getShipping(), 0.001);
        }
    }

    // ---------- test-fixture helper (not production logic) ----------

    /**
     * Adds a known combination of catalogue items so the cart's subtotal
     * equals exactly the target value used in the Scenario Outline Examples.
     * This is test setup convenience, not a Cart feature.
     */
    private void buildCartForSubtotal(double target) {
        int cents = (int) Math.round(target * 100);
        switch (cents) {
            case 2000 -> cart().addItem("Pen", 10);                                   // $20.00
            case 6000 -> cart().addItem("Headphones", 1);                             // $60.00
            case 9900 -> {                                                            // $99.00
                cart().addItem("Backpack", 2);
                cart().addItem("Notebook", 3);
                cart().addItem("Pen", 2);
            }
            case 10000 -> {                                                           // $100.00
                cart().addItem("Backpack", 2);
                cart().addItem("Notebook", 4);
            }
            case 4500 -> {                                                            // $45.00
                cart().addItem("Backpack", 1);
                cart().addItem("Notebook", 1);
            }
            case 5000 -> cart().addItem("Notebook", 10);                             // $50.00
            default -> throw new IllegalStateException(
                    "No known item combination reaches subtotal $" + target);
        }
    }
}
