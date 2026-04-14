package app.persistence;

import app.config.DatabaseConfig;
import app.entities.Material;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MaterialMapper {

    public static List<Material> getAllMaterials() {

        List<Material> materials = new ArrayList<>();

        String sql = "SELECT material_id, name, price FROM material ORDER BY price";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("material_id");
                String name = rs.getString("name");
                int price = rs.getInt("price");

                materials.add(new Material(id, name, price));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return materials;
    }
}