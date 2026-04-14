package app.entities;

public class Order {

    private int orderId;
    private String username;

    public Order(int orderId, String username) {
        this.orderId = orderId;
        this.username = username;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getUsername() {
        return username;
    }
}