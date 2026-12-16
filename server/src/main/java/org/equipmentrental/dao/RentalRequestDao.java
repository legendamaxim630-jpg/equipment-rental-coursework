
package org.equipmentrental.dao;

import org.equipmentrental.config.DatabaseConnection;
import org.equipmentrental.model.RentalRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalRequestDao {

    public RentalRequest create(RentalRequest request) throws SQLException {
        String sql = """
                INSERT INTO rental_request
                (client_id, equipment_id, start_date, end_date,
                 quantity, status, f1, f2, f3, priority_index)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, request.getClientId());
            statement.setLong(2, request.getEquipmentId());
            statement.setDate(3, Date.valueOf(request.getStartDate()));
            statement.setDate(4, Date.valueOf(request.getEndDate()));
            statement.setInt(5, request.getQuantity());
            statement.setString(6, request.getStatus());
            statement.setDouble(7, request.getF1());
            statement.setDouble(8, request.getF2());
            statement.setDouble(9, request.getF3());
            statement.setDouble(10, request.getPriorityIndex());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    request.setId(keys.getLong(1));
                }
            }
        }

        return request;
    }

    public List<RentalRequest> findAll() throws SQLException {
        String sql = "SELECT * FROM rental_request";
        List<RentalRequest> requests = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                requests.add(mapRow(result));
            }
        }

        return requests;
    }

    public Optional<RentalRequest> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM rental_request WHERE id = ?";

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

    public boolean update(RentalRequest request) throws SQLException {
        String sql = """
                UPDATE rental_request
                SET client_id = ?, equipment_id = ?, start_date = ?,
                    end_date = ?, quantity = ?, status = ?,
                    f1 = ?, f2 = ?, f3 = ?, priority_index = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, request.getClientId());
            statement.setLong(2, request.getEquipmentId());
            statement.setDate(3, Date.valueOf(request.getStartDate()));
            statement.setDate(4, Date.valueOf(request.getEndDate()));
            statement.setInt(5, request.getQuantity());
            statement.setString(6, request.getStatus());
            statement.setDouble(7, request.getF1());
            statement.setDouble(8, request.getF2());
            statement.setDouble(9, request.getF3());
            statement.setDouble(10, request.getPriorityIndex());
            statement.setLong(11, request.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM rental_request WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private RentalRequest mapRow(ResultSet result) throws SQLException {
        RentalRequest request = new RentalRequest();
        request.setId(result.getLong("id"));
        request.setClientId(result.getLong("client_id"));
        request.setEquipmentId(result.getLong("equipment_id"));
        request.setStartDate(result.getDate("start_date").toLocalDate());
        request.setEndDate(result.getDate("end_date").toLocalDate());
        request.setQuantity(result.getInt("quantity"));
        request.setStatus(result.getString("status"));
        request.setF1(result.getDouble("f1"));
        request.setF2(result.getDouble("f2"));
        request.setF3(result.getDouble("f3"));
        request.setPriorityIndex(result.getDouble("priority_index"));
        return request;
    }
}
