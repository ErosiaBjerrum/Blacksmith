package app;

import app.entities.*;
import app.persistence.*;

import java.util.List;

import app.config.ThymeleafConfig;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;

public class Main {
    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {
            config.fileRenderer(new JavalinThymeleaf(ThymeleafConfig.templateEngine()));
            config.staticFiles.add("/public");
        }).start(7070);

        app.get("/", ctx -> ctx.render("index"));

        app.get("/create_user", ctx -> ctx.render("create_user"));

        // >>> OPRET BRUGER <<<

        app.post("/create_user", ctx -> {
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");
            String role = ctx.formParam("role");

            if (role.equals("customer")) {
                boolean created = CustomerMapper.createCustomer(username, password);

                if (created) {
                    int customerId = CustomerMapper.getCustomerIdByUsername(username);

                    ctx.sessionAttribute("username", username);
                    ctx.sessionAttribute("role", "customer");
                    ctx.sessionAttribute("customerId", customerId);

                    ctx.redirect("/purchase");
                } else {
                    ctx.attribute("error", "Brugernavnet findes allerede.");
                    ctx.render("create_user");
                }
                return;
            }

            if (role.equals("admin")) {
                boolean created = AdminMapper.createAdmin(username, password);

                if (created) {
                    ctx.sessionAttribute("username", username);
                    ctx.sessionAttribute("role", "admin");

                    ctx.redirect("/admin/orders");
                } else {
                    ctx.attribute("error", "Brugernavnet findes allerede. Vælg et andet.");
                    ctx.render("create_user");
                }
                return;
            }

            ctx.attribute("error", "Du skal vælge en rolle.");
            ctx.render("create_user");
        });

        // >>> LOG PÅ <<<

        app.post("/login", ctx -> {
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");

            boolean isCustomer = CustomerMapper.loginCustomer(username, password);
            boolean isAdmin = AdminMapper.loginAdmin(username, password);

            if (isCustomer) {

                int customerId = CustomerMapper.getCustomerIdByUsername(username);

                ctx.sessionAttribute("username", username);
                ctx.sessionAttribute("role", "customer");
                ctx.sessionAttribute("customerId", customerId);

                ctx.redirect("/purchase");

            } else if (isAdmin) {

                ctx.sessionAttribute("username", username);
                ctx.sessionAttribute("role", "admin");

                ctx.redirect("/admin/orders");

            } else {
                ctx.attribute("error", "Forkert brugernavn eller adgangskode.");
                ctx.attribute("username", username);
                ctx.render("index");
            }
        });


        app.post("/add-to-cart", ctx -> {
            int weaponId = Integer.parseInt(ctx.formParam("weapon"));
            int materialId = Integer.parseInt(ctx.formParam("material"));
            int quantity = Integer.parseInt(ctx.formParam("quantity"));

            List<Weapon> weapons = WeaponMapper.getAllWeapons();
            List<Material> materials = MaterialMapper.getAllMaterials();

            int weaponPrice = 0;
            int materialPrice = 0;

            String weaponName = "";
            String materialName = "";

            for (Weapon weapon : weapons) {
                if (weapon.getId() == weaponId) {
                    weaponName = weapon.getName();
                    weaponPrice = weapon.getPrice();
                    break;
                }
            }

            for (Material material : materials) {
                if (material.getId() == materialId) {
                    materialName = material.getName();
                    materialPrice = material.getPrice();
                    break;
                }
            }

            int price = (weaponPrice + materialPrice) * quantity;

            OrderLine orderLine = new OrderLine(weaponId, materialId, quantity, weaponName, materialName, price);

            Cart cart = ctx.sessionAttribute("cart");

            if (cart == null) {
                cart = new Cart();
                ctx.sessionAttribute("cart", cart);
            }

            cart.addOrderLine(orderLine);

            ctx.redirect("/purchase");
        });

        app.get("/purchase", ctx -> {
            List<Weapon> weapons = WeaponMapper.getAllWeapons();
            List<Material> materials = MaterialMapper.getAllMaterials();

            Cart cart = ctx.sessionAttribute("cart");

            if (cart == null) {
                cart = new Cart();
                ctx.sessionAttribute("cart", cart);
            }

            int customerId = ctx.sessionAttribute("customerId");
            int balance = CustomerMapper.getCustomerBalanceById(customerId);

            ctx.attribute("balance", balance);
            ctx.attribute("weapons", weapons);
            ctx.attribute("materials", materials);

            ctx.render("purchase");
        });

        app.get("/cart", ctx -> {

            Cart cart = ctx.sessionAttribute("cart");

            int customerId = ctx.sessionAttribute("customerId");
            int balance = CustomerMapper.getCustomerBalanceById(customerId);

            int totalPrice = 0;

            if (cart != null) {
                for (OrderLine line : cart.getOrderLines()) {
                    totalPrice += line.getPrice();
                }
            }

            ctx.attribute("cart", cart);
            ctx.attribute("balance", balance);
            ctx.attribute("totalPrice", totalPrice);

            ctx.render("cart");
        });

        // >>> FJERN FRA KURV <<<

        app.post("/remove-from-cart", ctx -> {

            int index = Integer.parseInt(ctx.formParam("index"));

            Cart cart = ctx.sessionAttribute("cart");

            if (cart != null) {
                cart.removeOrderLine(index);
            }

            ctx.redirect("/cart");
        });

        app.post("/checkout", ctx -> {

            Cart cart = ctx.sessionAttribute("cart");
            int customerId = ctx.sessionAttribute("customerId");

            int oldBalance = CustomerMapper.getCustomerBalanceById(customerId);

            int totalPrice = 0;
            for (OrderLine line : cart.getOrderLines()) {
                totalPrice += line.getPrice();
            }

            int newBalance = oldBalance - totalPrice;

            if (newBalance < 0) {
                ctx.attribute("cart", cart);
                ctx.attribute("balance", oldBalance);
                ctx.attribute("error", "Du har ikke saldo nok til dette køb.");
                ctx.render("cart");
                return;
            }

            CustomerMapper.updateCustomerBalance(customerId, newBalance);
            OrderMapper.saveOrder(cart, customerId);

            ctx.attribute("cart", cart);
            ctx.attribute("balance", newBalance);

            ctx.sessionAttribute("cart", new Cart());

            ctx.render("confirmation");
        });


        app.get("/admin/orders", ctx -> {

            List<Order> orders = OrderMapper.getAllOrders();
            ctx.attribute("orders", orders);

            String orderIdParam = ctx.queryParam("orderId");

            if (orderIdParam != null) {
                int orderId = Integer.parseInt(orderIdParam);
                List<OrderLine> selectedOrderLines = OrderMapper.getOrderLinesByOrderId(orderId);

                ctx.attribute("selectedOrderId", orderId);
                ctx.attribute("selectedOrderLines", selectedOrderLines);
            }

            ctx.render("admin_orders");
        });

    }
}