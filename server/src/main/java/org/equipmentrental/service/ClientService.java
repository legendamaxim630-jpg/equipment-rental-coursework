package org.equipmentrental.service;

import org.equipmentrental.dao.ClientDao;
import org.equipmentrental.model.Client;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientService {

    private static final Logger LOGGER =
            Logger.getLogger(ClientService.class.getName());

    private final ClientDao clientDao = new ClientDao();

    public Client create(Client client) throws SQLException {
        validate(client);

        try {
            Client saved = clientDao.create(client);
            LOGGER.info("Створено клієнта ID=" + saved.getId());
            return saved;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Помилка створення клієнта", e);
            throw e;
        }
    }

    public List<Client> findAll() throws SQLException {
        return clientDao.findAll();
    }

    public Client findById(Long id) throws SQLException {
        return clientDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Клієнта з ID " + id + " не знайдено"));
    }

    public boolean update(Client client) throws SQLException {
        validate(client);

        if (client.getId() == null || clientDao.findById(client.getId()).isEmpty()) {
            throw new IllegalArgumentException("Клієнта не знайдено");
        }

        boolean updated = clientDao.update(client);

        if (updated) {
            LOGGER.info("Оновлено клієнта ID=" + client.getId());
        }

        return updated;
    }

    public boolean delete(Long id) throws SQLException {
        boolean deleted = clientDao.delete(id);

        if (deleted) {
            LOGGER.info("Видалено клієнта ID=" + id);
        }

        return deleted;
    }

    private void validate(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Клієнт не може бути null");
        }

        if (client.getFullName() == null || client.getFullName().isBlank()) {
            throw new IllegalArgumentException("Вкажіть ПІБ клієнта");
        }

        if (client.getPhone() == null || client.getPhone().isBlank()) {
            throw new IllegalArgumentException("Вкажіть телефон клієнта");
        }

        if (client.getFullName().length() > 150 ||
                client.getPhone().length() > 30 ||
                (client.getEmail() != null && client.getEmail().length() > 150)) {
            throw new IllegalArgumentException("Перевищено допустиму довжину поля");
        }
    }
}
