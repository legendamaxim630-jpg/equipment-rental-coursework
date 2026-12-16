
package org.equipmentrental.service;

import org.equipmentrental.dao.RentalContractDao;
import org.equipmentrental.model.RentalContract;
import org.equipmentrental.model.RentalRequest;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class RentalContractService {

    private static final Logger LOGGER =
            Logger.getLogger(RentalContractService.class.getName());

    private final RentalContractDao contractDao = new RentalContractDao();
    private final RentalRequestService requestService =
            new RentalRequestService();

    public RentalContract create(RentalContract contract)
            throws SQLException {

        validate(contract);

        RentalRequest request =
                requestService.findById(contract.getRequestId());

        if (!"ПІДТВЕРДЖЕНО".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Договір можна створити лише для підтвердженої заявки");
        }

        for (RentalContract existing : contractDao.findAll()) {
            if (existing.getRequestId().equals(contract.getRequestId())
                    || existing.getContractNumber().equals(
                    contract.getContractNumber())) {
                throw new IllegalArgumentException(
                        "Для заявки вже існує договір або номер зайнятий");
            }
        }

        RentalContract saved = contractDao.create(contract);

        LOGGER.info("Створено договір ID=" + saved.getId());

        return saved;
    }

    public List<RentalContract> findAll() throws SQLException {
        return contractDao.findAll();
    }

    public RentalContract findById(Long id) throws SQLException {
        return contractDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Договір з ID " + id + " не знайдено"));
    }

    public boolean update(RentalContract contract) throws SQLException {
        validate(contract);

        if (contract.getId() == null ||
                contractDao.findById(contract.getId()).isEmpty()) {
            throw new IllegalArgumentException("Договір не знайдено");
        }

        RentalRequest request =
                requestService.findById(contract.getRequestId());

        if (!"ПІДТВЕРДЖЕНО".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Заявка повинна бути підтверджена");
        }

        for (RentalContract existing : contractDao.findAll()) {
            if (!existing.getId().equals(contract.getId())
                    && (existing.getRequestId().equals(contract.getRequestId())
                    || existing.getContractNumber().equals(
                    contract.getContractNumber()))) {
                throw new IllegalArgumentException(
                        "Заявка вже має договір або номер зайнятий");
            }
        }

        boolean updated = contractDao.update(contract);

        if (updated) {
            LOGGER.info("Оновлено договір ID=" + contract.getId());
        }

        return updated;
    }

    public boolean delete(Long id) throws SQLException {
        boolean deleted = contractDao.delete(id);

        if (deleted) {
            LOGGER.info("Видалено договір ID=" + id);
        }

        return deleted;
    }

    void validate(RentalContract contract) {
        if (contract == null) {
            throw new IllegalArgumentException("Договір не може бути null");
        }

        if (contract.getRequestId() == null) {
            throw new IllegalArgumentException("Вкажіть заявку");
        }

        if (contract.getContractNumber() == null ||
                contract.getContractNumber().isBlank()) {
            throw new IllegalArgumentException("Вкажіть номер договору");
        }

        if (contract.getContractNumber().length() > 50) {
            throw new IllegalArgumentException(
                    "Номер договору не може перевищувати 50 символів");
        }

        if (contract.getContractDate() == null) {
            throw new IllegalArgumentException("Вкажіть дату договору");
        }

        if (contract.getTotalPrice() == null ||
                contract.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Вартість договору має бути більшою за нуль");
        }
    }
}
