
package org.equipmentrental.dao;

import org.equipmentrental.config.DatabaseConnection;
import org.equipmentrental.model.RentalContract;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalContractDao {

    public RentalContract create(RentalContract contract) throws SQLException {
        String sql = """
                INSERT INTO rental_contract
                (request_id, contract_number, contract_date, total_price)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, contract.getRequestId());
            statement.setString(2, contract.getContractNumber());
            statement.setDate(3, Date.valueOf(contract.getContractDate()));
            statement.setBigDecimal(4, contract.getTotalPrice());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    contract.setId(keys.getLong(1));
                }
            }
        }

        return contract;
    }

    public List<RentalContract> findAll() throws SQLException {
        String sql = "SELECT * FROM rental_contract";
        List<RentalContract> contracts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                contracts.add(mapRow(result));
            }
        }

        return contracts;
    }

    public Optional<RentalContract> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM rental_contract WHERE id = ?";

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

    public boolean update(RentalContract contract) throws SQLException {
        String sql = """
                UPDATE rental_contract
                SET request_id = ?, contract_number = ?,
                    contract_date = ?, total_price = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, contract.getRequestId());
            statement.setString(2, contract.getContractNumber());
            statement.setDate(3, Date.valueOf(contract.getContractDate()));
            statement.setBigDecimal(4, contract.getTotalPrice());
            statement.setLong(5, contract.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM rental_contract WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private RentalContract mapRow(ResultSet result) throws SQLException {
        RentalContract contract = new RentalContract();
        contract.setId(result.getLong("id"));
        contract.setRequestId(result.getLong("request_id"));
        contract.setContractNumber(result.getString("contract_number"));
        contract.setContractDate(result.getDate("contract_date").toLocalDate());
        contract.setTotalPrice(result.getBigDecimal("total_price"));
        return contract;
    }
}
