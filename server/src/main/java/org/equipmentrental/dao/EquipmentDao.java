
package org.equipmentrental.dao;

import org.equipmentrental.config.DatabaseConnection;
import org.equipmentrental.model.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipmentDao {

    public Equipment create(Equipment equipment) throws SQLException {
        String sql = """
                INSERT INTO equipment
                (name, category, inventory_number, daily_price,
                 total_quantity, available_quantity)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, equipment.getName());
            statement.setString(2, equipment.getCategory());
            statement.setString(3, equipment.getInventoryNumber());
            statement.setBigDecimal(4, equipment.getDailyPrice());
            statement.setInt(5, equipment.getTotalQuantity());
            statement.setInt(6, equipment.getAvailableQuantity());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    equipment.setId(keys.getLong(1));
                }
            }
        }

        return equipment;
    }

    public List<Equipment> findAll() throws SQLException {
        String sql = "SELECT * FROM equipment";
        List<Equipment> equipmentList = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                equipmentList.add(mapRow(result));
            }
        }

        return equipmentList;
    }

    public Optional<Equipment> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM equipment WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapRow(result));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(Equipment equipment) throws SQLException {
        String sql = """
                UPDATE equipment
                SET name = ?, category = ?, inventory_number = ?,
                    daily_price = ?, total_quantity = ?,
                    available_quantity = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, equipment.getName());
            statement.setString(2, equipment.getCategory());
            statement.setString(3, equipment.getInventoryNumber());
            statement.setBigDecimal(4, equipment.getDailyPrice());
            statement.setInt(5, equipment.getTotalQuantity());
            statement.setInt(6, equipment.getAvailableQuantity());
            statement.setLong(7, equipment.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM equipment WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Equipment mapRow(ResultSet result) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(result.getLong("id"));
        equipment.setName(result.getString("name"));
        equipment.setCategory(result.getString("category"));
        equipment.setInventoryNumber(result.getString("inventory_number"));
        equipment.setDailyPrice(result.getBigDecimal("daily_price"));
        equipment.setTotalQuantity(result.getInt("total_quantity"));
        equipment.setAvailableQuantity(result.getInt("available_quantity"));
        return equipment;
    }
}
