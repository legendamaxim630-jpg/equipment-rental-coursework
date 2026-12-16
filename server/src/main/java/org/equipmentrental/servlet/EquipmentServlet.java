
package org.equipmentrental.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.equipmentrental.model.Equipment;
import org.equipmentrental.service.EquipmentService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class EquipmentServlet extends HttpServlet {

    private final EquipmentService equipmentService = new EquipmentService();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String idParameter = request.getParameter("id");

            if (idParameter == null) {
                objectMapper.writeValue(
                        response.getWriter(),
                        equipmentService.findAll()
                );
            } else {
                Long id = Long.parseLong(idParameter);

                objectMapper.writeValue(
                        response.getWriter(),
                        equipmentService.findById(id)
                );
            }

        } catch (NumberFormatException e) {
            sendError(response, 400, "Некоректний ID");
        } catch (IllegalArgumentException e) {
            sendError(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Помилка бази даних");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Equipment equipment = objectMapper.readValue(
                    request.getInputStream(),
                    Equipment.class
            );

            Equipment created = equipmentService.create(equipment);

            response.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(response.getWriter(), created);

        } catch (IllegalArgumentException e) {
            sendError(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Помилка бази даних");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Equipment equipment = objectMapper.readValue(
                    request.getInputStream(),
                    Equipment.class
            );

            boolean updated = equipmentService.update(equipment);

            if (updated) {
                objectMapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Обладнання оновлено")
                );
            } else {
                sendError(response, 404, "Обладнання не знайдено");
            }

        } catch (IllegalArgumentException e) {
            sendError(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Помилка бази даних");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String idParameter = request.getParameter("id");

            if (idParameter == null) {
                sendError(response, 400, "Не вказано ID обладнання");
                return;
            }

            Long id = Long.parseLong(idParameter);

            boolean deleted = equipmentService.delete(id);

            if (deleted) {
                objectMapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Обладнання видалено")
                );
            } else {
                sendError(response, 404, "Обладнання не знайдено");
            }

        } catch (NumberFormatException e) {
            sendError(response, 400, "Некоректний ID");
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Помилка бази даних");
        }
    }

    private void sendError(HttpServletResponse response,
                           int status,
                           String message) throws IOException {

        response.setStatus(status);

        objectMapper.writeValue(
                response.getWriter(),
                Map.of("error", message)
        );
    }
}
