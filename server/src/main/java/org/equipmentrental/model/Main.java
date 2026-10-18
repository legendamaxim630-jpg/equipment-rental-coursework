 package org.equipmentrental.model;

import org.equipmentrental.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        System.out.println("Перевірка підключення до MySQL...");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            if (connection.isValid(5)) {
                System.out.println("Підключення успішне!");
                System.out.println("База: " + connection.getCatalog());
            } else {
                System.out.println("З'єднання недійсне.");
            }

        } catch (SQLException e) {
            System.err.println("Помилка підключення:");
            System.err.println(e.getMessage());
        }
    }
}
