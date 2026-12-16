
package org.equipmentrental.service;

import org.equipmentrental.dao.EquipmentDao;
import org.equipmentrental.model.Equipment;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class EquipmentService {

    private static final Logger LOGGER =
            Logger.getLogger(EquipmentService.class.getName());

    private final EquipmentDao equipmentDao = new EquipmentDao();

    public Equipment create(Equipment equipment) throws SQLException {
        validate(equipment);

        Equipment saved = equipmentDao.create(equipment);
        LOGGER.info("Створено обладнання ID=" + saved.getId());

        return saved;
    }

    public List<Equipment> findAll() throws SQLException {
        return equipmentDao.findAll();
    }

    public Equipment findById(Long id) throws SQLException {
        return equipmentDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Обладнання з ID " + id + " не знайдено"));
    }

    public boolean update(Equipment equipment) throws SQLException {
        validate(equipment);

        if (equipment.getId() == null ||
                equipmentDao.findById(equipment.getId()).isEmpty()) {
            throw new IllegalArgumentException("Обладнання не знайдено");
        }

        boolean updated = equipmentDao.update(equipment);

        if (updated) {
            LOGGER.info("Оновлено обладнання ID=" + equipment.getId());
        }

        return updated;
    }

    public boolean delete(Long id) throws SQLException {
        boolean deleted = equipmentDao.delete(id);

        if (deleted) {
            LOGGER.info("Видалено обладнання ID=" + id);
        }

        return deleted;
    }

    private void validate(Equipment equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException("Обладнання не може бути null");
        }

        if (equipment.getName() == null || equipment.getName().isBlank()) {
            throw new IllegalArgumentException("Вкажіть назву обладнання");
        }

        if (equipment.getCategory() == null || equipment.getCategory().isBlank()) {
            throw new IllegalArgumentException("Вкажіть категорію обладнання");
        }

        if (equipment.getInventoryNumber() == null ||
                equipment.getInventoryNumber().isBlank()) {
            throw new IllegalArgumentException("Вкажіть інвентарний номер");
        }

        if (equipment.getDailyPrice() == null ||
                equipment.getDailyPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за нуль");
        }

        if (equipment.getTotalQuantity() == null ||
                equipment.getAvailableQuantity() == null ||
                equipment.getTotalQuantity() < 0 ||
                equipment.getAvailableQuantity() < 0 ||
                equipment.getAvailableQuantity() > equipment.getTotalQuantity()) {
            throw new IllegalArgumentException("Некоректна кількість обладнання");
        }
    }
}
