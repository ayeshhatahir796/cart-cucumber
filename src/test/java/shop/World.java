package shop;

/**
 * Shared state injected (via cucumber-picocontainer) into every step class
 * in the same scenario. This is how "When" and "Then" steps, which Cucumber
 * may put in different classes, see the same cart and the same caught
 * exception without relying on static fields.
 */
public class World {
    private Cart cart;
    private Exception caughtException;

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Exception getCaughtException() {
        return caughtException;
    }

    public void setCaughtException(Exception caughtException) {
        this.caughtException = caughtException;
    }
}
