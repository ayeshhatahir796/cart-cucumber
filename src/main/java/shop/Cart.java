package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A simple in-memory shopping cart.
 *
 * Business rules (see lab spec):
 *  - Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60.
 *  - Max 10 units of any one item.
 *  - Quantity must be >= 1 when adding.
 *  - Adding an item already present increases its quantity.
 *  - Discount codes: SAVE10 = 10% off any subtotal.
 *                     SAVE20 = 20% off when subtotal >= $100.
 *                     anything else = "Invalid code".
 *  - Shipping: $5, free when the DISCOUNTED subtotal is >= $50.
 */
public class Cart {

    public static final int MAX_QUANTITY_PER_ITEM = 10;
    public static final double SHIPPING_COST = 5.0;
    public static final double FREE_SHIPPING_THRESHOLD = 50.0;

    private static final Map<String, Double> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 2.0);
        CATALOGUE.put("Notebook", 5.0);
        CATALOGUE.put("Backpack", 40.0);
        CATALOGUE.put("Headphones", 60.0);
    }

    // insertion order preserved, which is handy for predictable test assertions
    private final Map<String, Integer> items = new LinkedHashMap<>();

    private String discountCode = null;

    public void addItem(String name, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (!CATALOGUE.containsKey(name)) {
            throw new IllegalArgumentException("Unknown item: " + name);
        }

        int currentQuantity = items.getOrDefault(name, 0);
        int newQuantity = currentQuantity + quantity;

        if (newQuantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "Cannot have more than " + MAX_QUANTITY_PER_ITEM + " of " + name + " in the cart");
        }

        items.put(name, newQuantity);
    }

    public void removeItem(String name) {
        items.remove(name);
    }

    public int getQuantity(String name) {
        return items.getOrDefault(name, 0);
    }

    public boolean contains(String name) {
        return items.containsKey(name) && items.get(name) > 0;
    }

    public void applyDiscountCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new IllegalArgumentException("Invalid code");
        }
        this.discountCode = code;
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            double price = CATALOGUE.get(entry.getKey());
            subtotal += price * entry.getValue();
        }
        return round2(subtotal);
    }

    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        if ("SAVE10".equals(discountCode)) {
            return round2(subtotal * 0.90);
        }
        if ("SAVE20".equals(discountCode) && subtotal >= 100.0) {
            return round2(subtotal * 0.80);
        }
        // SAVE20 requested but subtotal < 100 simply doesn't apply (no error here;
        // the error for a truly invalid code already happened in applyDiscountCode)
        return subtotal;
    }

    public double getShipping() {
        if (items.isEmpty()) {
            return 0.0; // nothing to ship
        }
        return getDiscountedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0.0 : SHIPPING_COST;
    }

    public double getTotal() {
        return round2(getDiscountedSubtotal() + getShipping());
    }

    public static double priceOf(String name) {
        return CATALOGUE.get(name);
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
