
package org.equipmentrental.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.equipmentrental.model.RentalRequest;
import org.equipmentrental.service.RentalRequestService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class RentalRequestServlet extends HttpServlet {

    private final RentalRequestService service = new RentalRequestService();

    private final ObjectMapper mapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String idParameter = request.getParameter("id");

            if (idParameter == null) {
                mapper.writeValue(response.getWriter(), service.findAll());
            } else {
                mapper.writeValue(
                        response.getWriter(),
                        service.findById(Long.parseLong(idParameter))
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

        String action = request.getParameter("action");

        if (action != null) {
            try {
                String idParameter = request.getParameter("id");

                if (idParameter == null) {
                    sendError(response, 400, "Не вказано ID заявки");
                    return;
                }

                Long id = Long.parseLong(idParameter);

                switch (action) {
                    case "approve" -> service.approve(id);
                    case "issue" -> service.issue(id);
                    case "return" -> service.returnEquipment(id);
                    default -> {
                        sendError(response, 400, "Невідома операція");
                        return;
                    }
                }

                mapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Статус заявки змінено")
                );

            } catch (NumberFormatException e) {
                sendError(response, 400, "Некоректний ID");
            } catch (IllegalArgumentException e) {
                sendError(response, 400, e.getMessage());
            } catch (SQLException e) {
                e.printStackTrace();
                sendError(response, 500, "Помилка бази даних");
            }

            return;
        }

        try {
            RentalRequest rentalRequest = mapper.readValue(
                    request.getInputStream(),
                    RentalRequest.class
            );

            RentalRequest created = service.create(rentalRequest);

            response.setStatus(HttpServletResponse.SC_CREATED);
            mapper.writeValue(response.getWriter(), created);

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
            RentalRequest rentalRequest = mapper.readValue(
                    request.getInputStream(),
                    RentalRequest.class
            );

            boolean updated = service.update(rentalRequest);

            if (updated) {
                mapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Заявку оновлено")
                );
            } else {
                sendError(response, 404, "Заявку не знайдено");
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
                sendError(response, 400, "Не вказано ID заявки");
                return;
            }

            boolean deleted = service.delete(Long.parseLong(idParameter));

            if (deleted) {
                mapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Заявку видалено")
                );
            } else {
                sendError(response, 404, "Заявку не знайдено");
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
        mapper.writeValue(
                response.getWriter(),
                Map.of("error", message)
        );
    }
}
