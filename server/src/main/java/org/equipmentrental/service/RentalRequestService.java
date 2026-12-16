
package org.equipmentrental.service;

import org.equipmentrental.dao.EquipmentDao;
import org.equipmentrental.dao.RentalRequestDao;
import org.equipmentrental.model.Equipment;
import org.equipmentrental.model.RentalRequest;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

public class RentalRequestService {

    private static final Logger LOGGER =
            Logger.getLogger(RentalRequestService.class.getName());

    private final RentalRequestDao requestDao = new RentalRequestDao();
    private final ClientService clientService = new ClientService();
    private final EquipmentDao equipmentDao = new EquipmentDao();

    public RentalRequest create(RentalRequest request) throws SQLException {
        validate(request);

        clientService.findById(request.getClientId());
        Equipment equipment = getEquipment(request.getEquipmentId());

        if (request.getQuantity() > equipment.getAvailableQuantity()) {
            throw new IllegalArgumentException(
                    "Недостатньо доступного обладнання");
        }

        request.setStatus("СТВОРЕНО");
        request.setPriorityIndex(calculatePriority(
                request.getF1(), request.getF2(), request.getF3()));

        RentalRequest saved = requestDao.create(request);

        LOGGER.info("Створено заявку ID=" + saved.getId()
                + ", інтегральний показник=" + saved.getPriorityIndex());

        return saved;
    }

    public List<RentalRequest> findAll() throws SQLException {
        return requestDao.findAll();
    }

    public RentalRequest findById(Long id) throws SQLException {
        return requestDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Заявку з ID " + id + " не знайдено"));
    }

    public boolean update(RentalRequest request) throws SQLException {
        validate(request);

        RentalRequest existing = findById(request.getId());

        if (!"СТВОРЕНО".equals(existing.getStatus())) {
            throw new IllegalArgumentException(
                    "Редагувати можна лише створені заявки");
        }

        clientService.findById(request.getClientId());
        Equipment equipment = getEquipment(request.getEquipmentId());

        int currentlyRequested = existing.getQuantity();

        int availableForThisRequest =
                equipment.getAvailableQuantity() + currentlyRequested;

        if (request.getQuantity() > availableForThisRequest) {
            throw new IllegalArgumentException(
                    "Недостатньо доступного обладнання");
        }

        request.setStatus(existing.getStatus());
        request.setPriorityIndex(calculatePriority(
                request.getF1(), request.getF2(), request.getF3()));

        boolean updated = requestDao.update(request);

        if (updated) {
            LOGGER.info("Оновлено заявку ID=" + request.getId());
        }

        return updated;
    }

    public boolean delete(Long id) throws SQLException {
        RentalRequest request = findById(id);

        if (!"СТВОРЕНО".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Видаляти можна лише створені заявки");
        }

        boolean deleted = requestDao.delete(id);

        if (deleted) {
            LOGGER.info("Видалено заявку ID=" + id);
        }

        return deleted;
    }

    public void approve(Long id) throws SQLException {
        changeStatus(id, "СТВОРЕНО", "ПІДТВЕРДЖЕНО");
    }

    public void issue(Long id) throws SQLException {
        RentalRequest request = findById(id);

        if (!"ПІДТВЕРДЖЕНО".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Видавати можна лише підтверджені заявки");
        }

        Equipment equipment = getEquipment(request.getEquipmentId());

        if (equipment.getAvailableQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException(
                    "Недостатньо обладнання для видачі");
        }

        equipment.setAvailableQuantity(
                equipment.getAvailableQuantity() - request.getQuantity());

        equipmentDao.update(equipment);

        request.setStatus("ВИДАНО");
        requestDao.update(request);

        LOGGER.info("Обладнання видано за заявкою ID=" + id);
    }

    public void returnEquipment(Long id) throws SQLException {
        RentalRequest request = findById(id);

        if (!"ВИДАНО".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Повернути можна лише видане обладнання");
        }

        Equipment equipment = getEquipment(request.getEquipmentId());

        int newAvailableQuantity =
                equipment.getAvailableQuantity() + request.getQuantity();

        if (newAvailableQuantity > equipment.getTotalQuantity()) {
            throw new IllegalStateException(
                    "Кількість обладнання перевищить загальний запас");
        }

        equipment.setAvailableQuantity(newAvailableQuantity);
        equipmentDao.update(equipment);

        request.setStatus("ПОВЕРНУТО");
        requestDao.update(request);

        LOGGER.info("Обладнання повернуто за заявкою ID=" + id);
    }

    public double calculatePriority(double f1, double f2, double f3) {
        validateFactor(f1);
        validateFactor(f2);
        validateFactor(f3);

        return 0.40 * f1 + 0.35 * f2 + 0.25 * f3;
    }

    private void changeStatus(
            Long id, String expectedStatus, String newStatus)
            throws SQLException {

        RentalRequest request = findById(id);

        if (!expectedStatus.equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Неможливий перехід зі стану "
                            + request.getStatus() + " у " + newStatus);
        }

        request.setStatus(newStatus);
        requestDao.update(request);

        LOGGER.info("Заявка ID=" + id + ": " + newStatus);
    }

    private Equipment getEquipment(Long id) throws SQLException {
        return equipmentDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Обладнання з ID " + id + " не знайдено"));
    }


    private void validate(RentalRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Заявка не може бути null");
        }

        if (request.getClientId() == null ||
                request.getEquipmentId() == null) {
            throw new IllegalArgumentException(
                    "Потрібно вказати клієнта та обладнання");
        }

        if (request.getStartDate() == null ||
                request.getEndDate() == null ||
                request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Некоректні дати прокату");
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Кількість обладнання має бути більшою за нуль");
        }

        if (request.getF1() == null ||
                request.getF2() == null ||
                request.getF3() == null) {
            throw new IllegalArgumentException(
                    "Усі три фактори повинні мати значення");
        }

        validateFactor(request.getF1());
        validateFactor(request.getF2());
        validateFactor(request.getF3());
    }


    private void validateFactor(double factor) {
        if (!Double.isFinite(factor) || factor < 0 || factor > 100) {
            throw new IllegalArgumentException(
                    "Значення кожного фактора має бути від 0 до 100");
        }
    }
}
