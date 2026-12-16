
package org.equipmentrental.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.equipmentrental.model.RentalContract;
import org.equipmentrental.service.RentalContractService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class RentalContractServlet extends HttpServlet {

    private final RentalContractService service = new RentalContractService();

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

        try {
            RentalContract contract = mapper.readValue(
                    request.getInputStream(),
                    RentalContract.class
            );

            RentalContract created = service.create(contract);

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
            RentalContract contract = mapper.readValue(
                    request.getInputStream(),
                    RentalContract.class
            );

            boolean updated = service.update(contract);

            if (updated) {
                mapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Договір оновлено")
                );
            } else {
                sendError(response, 404, "Договір не знайдено");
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
                sendError(response, 400, "Не вказано ID договору");
                return;
            }

            boolean deleted = service.delete(Long.parseLong(idParameter));

            if (deleted) {
                mapper.writeValue(
                        response.getWriter(),
                        Map.of("message", "Договір видалено")
                );
            } else {
                sendError(response, 404, "Договір не знайдено");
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
