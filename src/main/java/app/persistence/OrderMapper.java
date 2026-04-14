package app.persistence;

import app.config.DatabaseConfig;
import app.entities.Cart;
import app.entities.Order;
import app.entities.OrderLine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    public static void saveOrder(Cart cart, int customerId) {

        try (Connection conn = DatabaseConfig.getConnection()) {

            String orderSql = "INSERT INTO orders (customer_id) VALUES (?) RETURNING order_id";

            PreparedStatement orderPs = conn.prepareStatement(orderSql);
            orderPs.setInt(1, customerId);

            ResultSet rs = orderPs.executeQuery();
            rs.next();

            int orderId = rs.getInt("order_id");

            String lineSql = "INSERT INTO order_line (order_id, weapon_id, material_id, quantity) VALUES (?, ?, ?, ?)";

            PreparedStatement linePs = conn.prepareStatement(lineSql);

            for (OrderLine line : cart.getOrderLines()) {
                linePs.setInt(1, orderId);
                linePs.setInt(2, line.getWeaponId());
                linePs.setInt(3, line.getMaterialId());
                linePs.setInt(4, line.getQuantity());
                linePs.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Order> getAllOrders() {

        List<Order> orders = new ArrayList<>();

        String sql = """
        SELECT o.order_id, c.username
        FROM orders o
        JOIN customer c ON o.customer_id = c.customer_id
        ORDER BY o.order_id
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                int orderId = rs.getInt("order_id");
                String username = rs.getString("username");
                System.out.println("Fundet ordre: " + orderId + " - " + username);

                orders.add(new Order(orderId, username));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return orders;
    }

    public static List<OrderLine> getOrderLinesByOrderId(int orderId) {

        List<OrderLine> orderLines = new ArrayList<>();

        String sql = """
        SELECT w.name AS weapon_name,
               m.name AS material_name,
               ol.weapon_id,
               ol.material_id,
               ol.quantity,
               (w.price + m.price) * ol.quantity AS total_price
        FROM order_line ol
        JOIN weapon w ON ol.weapon_id = w.weapon_id
        JOIN material m ON ol.material_id = m.material_id
        WHERE ol.order_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int weaponId = rs.getInt("weapon_id");
                int materialId = rs.getInt("material_id");
                int quantity = rs.getInt("quantity");
                String weaponName = rs.getString("weapon_name");
                String materialName = rs.getString("material_name");
                int totalPrice = rs.getInt("total_price");

                orderLines.add(new OrderLine(
                        weaponId,
                        materialId,
                        quantity,
                        weaponName,
                        materialName,
                        totalPrice
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return orderLines;
    }


}