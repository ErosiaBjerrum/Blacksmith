package app.persistence;

import app.config.DatabaseConfig;
import app.entities.Weapon;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WeaponMapper {

    public static List<Weapon> getAllWeapons() {

        List<Weapon> weapons = new ArrayList<>();

        String sql = "SELECT weapon_id, name, price FROM weapon ORDER BY price";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("weapon_id");
                String name = rs.getString("name");
                int price = rs.getInt("price");

                weapons.add(new Weapon(id, name, price));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return weapons;
    }
}