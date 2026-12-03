
package org.equipmentrental.client.importer;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.equipmentrental.client.model.Equipment;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class EquipmentCsvImporter {

    private static final Set<String> REQUIRED_HEADERS = Set.of(
            "name",
            "category",
            "inventoryNumber",
            "dailyPrice",
            "totalQuantity",
            "availableQuantity"
    );

    public List<Equipment> readEquipment(Path filePath)
            throws IOException {

        List<Equipment> equipmentList = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build();

        try (Reader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {

            Set<String> actualHeaders = parser.getHeaderMap().keySet();

            if (!actualHeaders.containsAll(REQUIRED_HEADERS)) {
                throw new IOException(
                        "CSV-файл повинен містити колонки: "
                                + REQUIRED_HEADERS
                );
            }

            for (CSVRecord record : parser) {
                try {
                    Equipment equipment = new Equipment();

                    equipment.setName(record.get("name"));
                    equipment.setCategory(record.get("category"));
                    equipment.setInventoryNumber(
                            record.get("inventoryNumber"));

                    equipment.setDailyPrice(
                            new BigDecimal(record.get("dailyPrice")));

                    equipment.setTotalQuantity(
                            Integer.parseInt(
                                    record.get("totalQuantity")));

                    equipment.setAvailableQuantity(
                            Integer.parseInt(
                                    record.get("availableQuantity")));

                    equipmentList.add(equipment);

                } catch (Exception e) {
                    throw new IOException(
                            "Помилка у CSV, рядок "
                                    + (record.getRecordNumber() + 1)
                                    + ": " + e.getMessage(),
                            e
                    );
                }
            }
        }

        if (equipmentList.isEmpty()) {
            throw new IOException("CSV-файл не містить записів обладнання.");
        }

        return equipmentList;
    }
}
