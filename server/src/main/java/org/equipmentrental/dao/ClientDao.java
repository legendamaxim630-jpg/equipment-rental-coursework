
package org.equipmentrental.dao;

import org.equipmentrental.config.DatabaseConnection;
import org.equipmentrental.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {

    public Client create(Client client) throws SQLException {
        String sql = "INSERT INTO client (full_name, phone, email) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, client.getFullName());
            statement.setString(2, client.getPhone());
            statement.setString(3, client.getEmail());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    client.setId(keys.getLong(1));
                }
            }
        }

        return client;
    }

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM client";
        List<Client> clients = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                clients.add(mapRow(result));
            }
        }

        return clients;
    }

    public Optional<Client> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id = ?";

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

    public boolean update(Client client) throws SQLException {
        String sql = """
                UPDATE client
                SET full_name = ?, phone = ?, email = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, client.getFullName());
            statement.setString(2, client.getPhone());
            statement.setString(3, client.getEmail());
            statement.setLong(4, client.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Client mapRow(ResultSet result) throws SQLException {
        Client client = new Client();
        client.setId(result.getLong("id"));
        client.setFullName(result.getString("full_name"));
        client.setPhone(result.getString("phone"));
        client.setEmail(result.getString("email"));
        return client;
    }
}
