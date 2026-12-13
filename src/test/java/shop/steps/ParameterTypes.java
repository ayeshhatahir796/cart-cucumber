package shop.steps;

import io.cucumber.java.ParameterType;

/**
 * Custom Cucumber Expression parameter type (Task 2C).
 *
 * {money} turns a feature-file literal like "$12.50" directly into a Double,
 * so step definitions never have to strip the "$" themselves. Used by
 * several Then steps below (cart subtotal, cart total, shipping cost,
 * discounted-subtotal-before-discount) -- more than the two required.
 */
public class ParameterTypes {

    @ParameterType("\\$-?\\d+(?:\\.\\d{1,2})?")
    public Double money(String value) {
        return Double.parseDouble(value.replace("$", ""));
    }
}
