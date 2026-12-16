package org.equipmentrental.client;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.fasterxml.jackson.core.type.TypeReference;
import javafx.scene.control.cell.PropertyValueFactory;
import org.equipmentrental.client.model.Client;
import org.equipmentrental.client.model.Equipment;
import org.equipmentrental.client.model.RentalRequest;
import org.equipmentrental.client.model.RentalContract;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import java.time.LocalDate;
import org.equipmentrental.client.importer.EquipmentCsvImporter;

import javafx.concurrent.Task;
import javafx.stage.FileChooser;
import javafx.scene.control.ProgressBar;

import java.io.File;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

import java.util.List;

public class MainApp extends Application {

    private BorderPane root;

    @Override
    public void start(Stage stage) {

        root = new BorderPane();

        Label title = new Label("СИСТЕМА ОРЕНДИ ОБЛАДНАННЯ");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label subtitle = new Label("Інформаційна система управління орендою");
        subtitle.setStyle("-fx-font-size: 13px;");

        VBox header = new VBox(8, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(25));
        header.setStyle("-fx-background-color: #e8eef5;");

        Button clientsButton = new Button("Клієнти");
        Button equipmentButton = new Button("Обладнання");
        Button requestsButton = new Button("Заявки");
        Button contractsButton = new Button("Договори");

        Button[] buttons = {
                clientsButton,
                equipmentButton,
                requestsButton,
                contractsButton
        };

        VBox menu = new VBox(15, buttons);
        menu.setPadding(new Insets(25));
        menu.setPrefWidth(180);
        menu.setStyle("-fx-background-color: #f2f2f2;");

        for (Button button : buttons) {
            button.setMaxWidth(Double.MAX_VALUE);
            button.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
        }

        Label welcome = new Label(
                "Вітаємо!\n\nОберіть потрібний розділ у меню зліва."
        );
        welcome.setStyle("-fx-font-size: 18px;");
        welcome.setPadding(new Insets(30));

        root.setTop(header);
        root.setLeft(menu);
        root.setCenter(welcome);

        clientsButton.setOnAction(e ->
                showSection("Клієнти", "Розділ керування клієнтами")
        );

        equipmentButton.setOnAction(e ->
                showSection("Обладнання", "Розділ обліку обладнання")
        );

        requestsButton.setOnAction(e ->
                showSection("Заявки", "Розділ управління заявками")
        );

        contractsButton.setOnAction(e ->
                showSection("Договори", "Розділ управління договорами")
        );

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Система оренди обладнання");
        stage.setMinWidth(700);
        stage.setMinHeight(450);
        stage.setScene(scene);
        stage.show();
    }



    private void showSection(String title, String description) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label text = new Label(description);

        if (title.equals("Клієнти")) {
            showClients(heading, text);
            return;
        }
        if (title.equals("Обладнання")) {
            showEquipment(heading, text);
            return;
        }
        if (title.equals("Заявки")) {
            showRequests(heading, text);
            return;
        }
        if (title.equals("Договори")) {
            showContracts(heading, text);
            return;
        }

        TextArea result = new TextArea();
        result.setEditable(false);
        result.setWrapText(true);

        Button loadButton = new Button("Завантажити дані із сервера");

        String endpoint = switch (title) {
            case "Обладнання" -> "/equipment";
            case "Заявки" -> "/requests";
            case "Договори" -> "/contracts";
            default -> "";
        };

        loadButton.setOnAction(e -> {
            try {
                result.setText(ApiClient.get(endpoint));
            } catch (Exception ex) {
                result.setText("Помилка: " + ex.getMessage());
            }
        });

        VBox content = new VBox(15, heading, text, loadButton, result);
        content.setPadding(new Insets(35));
        root.setCenter(content);
    }


    private void showClients(Label heading, Label description) {
        TableView<Client> table = new TableView<>();

        TableColumn<Client, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Client, String> nameColumn = new TableColumn<>("ПІБ");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Client, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Client, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        table.getColumns().addAll(
                idColumn, nameColumn, phoneColumn, emailColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        Button refreshButton = new Button("Оновити");
        Button addButton = new Button("Додати клієнта");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");

        Label status = new Label();

        refreshButton.setOnAction(e -> {
            try {
                String json = ApiClient.get("/clients");

                List<Client> clients = ApiClient.getMapper().readValue(
                        json,
                        new TypeReference<List<Client>>() {}
                );

                table.getItems().setAll(clients);
                status.setText("Завантажено записів: " + clients.size());

            } catch (Exception ex) {
                status.setText("Помилка: " + ex.getMessage());
            }
        });

        addButton.setOnAction(e -> {
            String name = askText("Новий клієнт", "Введіть ПІБ:", "");
            if (name == null) return;

            String phone = askText("Новий клієнт", "Введіть телефон:", "");
            if (phone == null) return;

            String email = askText("Новий клієнт", "Введіть email (необов'язково):", "");
            if (email == null) email = "";

            if (name.isBlank() || phone.isBlank()) {
                showMessage("Помилка", "ПІБ і телефон обов'язкові.");
                return;
            }

            try {
                Client client = new Client();
                client.setFullName(name.trim());
                client.setPhone(phone.trim());
                client.setEmail(email.trim());

                ApiClient.post("/clients", client);
                refreshButton.fire();

                showMessage("Успіх", "Клієнта додано.");

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        editButton.setOnAction(e -> {
            Client selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Спочатку виберіть клієнта в таблиці.");
                return;
            }

            String name = askText(
                    "Редагування клієнта",
                    "ПІБ:",
                    selected.getFullName()
            );
            if (name == null) return;

            String phone = askText(
                    "Редагування клієнта",
                    "Телефон:",
                    selected.getPhone()
            );
            if (phone == null) return;

            String email = askText(
                    "Редагування клієнта",
                    "Email:",
                    selected.getEmail() == null ? "" : selected.getEmail()
            );
            if (email == null) email = "";

            if (name.isBlank() || phone.isBlank()) {
                showMessage("Помилка", "ПІБ і телефон обов'язкові.");
                return;
            }

            try {
                selected.setFullName(name.trim());
                selected.setPhone(phone.trim());
                selected.setEmail(email.trim());

                ApiClient.put("/clients", selected);
                refreshButton.fire();

                showMessage("Успіх", "Дані клієнта оновлено.");

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            Client selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Спочатку виберіть клієнта в таблиці.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Видалення клієнта");
            confirmation.setHeaderText("Видалити клієнта " + selected.getFullName() + "?");
            confirmation.setContentText("Цю дію не можна скасувати.");

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            try {
                ApiClient.delete("/clients?id=" + selected.getId());
                refreshButton.fire();

                showMessage("Успіх", "Клієнта видалено.");

            } catch (Exception ex) {
                showMessage(
                        "Помилка видалення",
                        ex.getMessage() + "\nМожливо, клієнт має пов'язані заявки."
                );
            }
        });

        HBox buttons = new HBox(
                10, refreshButton, addButton, editButton, deleteButton
        );

        VBox content = new VBox(
                15, heading, description, buttons, table, status
        );

        content.setPadding(new Insets(30));
        VBox.setVgrow(table, Priority.ALWAYS);

        root.setCenter(content);

        refreshButton.fire();
    }

    private String askText(String title, String prompt, String initialValue) {
        TextInputDialog dialog = new TextInputDialog(initialValue);

        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        return dialog.showAndWait().orElse(null);
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



    private void showEquipment(Label heading, Label description) {
        TableView<Equipment> table = new TableView<>();

        TableColumn<Equipment, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Equipment, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Equipment, String> categoryColumn = new TableColumn<>("Категорія");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Equipment, String> inventoryColumn =
                new TableColumn<>("Інвентарний номер");
        inventoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("inventoryNumber"));

        TableColumn<Equipment, Object> priceColumn =
                new TableColumn<>("Ціна за день");
        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("dailyPrice"));

        TableColumn<Equipment, Integer> totalColumn =
                new TableColumn<>("Усього");
        totalColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalQuantity"));

        TableColumn<Equipment, Integer> availableColumn =
                new TableColumn<>("Доступно");
        availableColumn.setCellValueFactory(
                new PropertyValueFactory<>("availableQuantity"));

        table.getColumns().addAll(
                idColumn, nameColumn, categoryColumn,
                inventoryColumn, priceColumn,
                totalColumn, availableColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        Button refreshButton = new Button("Оновити");
        Button addButton = new Button("Додати обладнання");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button importButton = new Button("Імпорт CSV");

        Label status = new Label();

        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setVisible(false);
        progressBar.setManaged(false);

        Logger logger = Logger.getLogger(MainApp.class.getName());
        EquipmentCsvImporter csvImporter = new EquipmentCsvImporter();
        importButton.setOnAction(e -> {

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Виберіть CSV-файл обладнання");

            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("CSV-файли", "*.csv")
            );

            File selectedFile = fileChooser.showOpenDialog(
                    root.getScene().getWindow()
            );

            if (selectedFile == null) {
                return;
            }

            Path filePath = selectedFile.toPath();

            Task<Integer> importTask = new Task<>() {
                @Override
                protected Integer call() throws Exception {

                    logger.info("Початок імпорту CSV: " + filePath);

                    List<Equipment> equipmentList =
                            csvImporter.readEquipment(filePath);

                    int total = equipmentList.size();
                    int imported = 0;

                    updateProgress(0, total);

                    for (Equipment equipment : equipmentList) {

                        ApiClient.post("/equipment", equipment);

                        imported++;

                        updateProgress(imported, total);
                        updateMessage(
                                "Імпортовано: " + imported + " з " + total
                        );

                        logger.info(
                                "Імпортовано обладнання: "
                                        + equipment.getInventoryNumber()
                        );
                    }

                    logger.info("Імпорт завершено. Записів: " + imported);

                    return imported;
                }
            };

            progressBar.progressProperty().bind(
                    importTask.progressProperty()
            );

            status.textProperty().bind(
                    importTask.messageProperty()
            );

            progressBar.setVisible(true);
            progressBar.setManaged(true);
            importButton.setDisable(true);

            importTask.setOnSucceeded(event -> {

                int imported = importTask.getValue();

                progressBar.progressProperty().unbind();
                status.textProperty().unbind();

                progressBar.setVisible(false);
                progressBar.setManaged(false);
                importButton.setDisable(false);

                refreshButton.fire();

                status.setText("Імпортовано записів: " + imported);

                showMessage(
                        "Успішний імпорт",
                        "Додано обладнання: " + imported
                );
            });

            importTask.setOnFailed(event -> {

                progressBar.progressProperty().unbind();
                status.textProperty().unbind();

                progressBar.setVisible(false);
                progressBar.setManaged(false);
                importButton.setDisable(false);

                Throwable error = importTask.getException();

                logger.log(Level.SEVERE, "Помилка імпорту CSV", error);

                status.setText(
                        "Помилка імпорту: " + error.getMessage()
                );

                showMessage(
                        "Помилка імпорту",
                        error.getMessage()
                );
            });

            Thread importThread = new Thread(importTask);
            importThread.setDaemon(true);
            importThread.start();
        });


        refreshButton.setOnAction(e -> {
            try {
                String json = ApiClient.get("/equipment");

                List<Equipment> equipmentList =
                        ApiClient.getMapper().readValue(
                                json,
                                new TypeReference<List<Equipment>>() {}
                        );

                table.getItems().setAll(equipmentList);
                status.setText(
                        "Завантажено записів: " + equipmentList.size()
                );

            } catch (Exception ex) {
                status.setText("Помилка: " + ex.getMessage());
            }
        });

        addButton.setOnAction(e -> {
            String name = askText("Нове обладнання", "Назва:", "");
            if (name == null) return;

            String category = askText("Нове обладнання", "Категорія:", "");
            if (category == null) return;

            String inventory = askText(
                    "Нове обладнання", "Інвентарний номер:", "");
            if (inventory == null) return;

            String price = askText(
                    "Нове обладнання", "Ціна за день:", "");
            if (price == null) return;

            String quantity = askText(
                    "Нове обладнання", "Кількість одиниць:", "");
            if (quantity == null) return;

            try {
                Equipment equipment = new Equipment();

                equipment.setName(name.trim());
                equipment.setCategory(category.trim());
                equipment.setInventoryNumber(inventory.trim());
                equipment.setDailyPrice(new java.math.BigDecimal(price.trim()));

                int amount = Integer.parseInt(quantity.trim());

                equipment.setTotalQuantity(amount);
                equipment.setAvailableQuantity(amount);

                ApiClient.post("/equipment", equipment);

                refreshButton.fire();
                showMessage("Успіх", "Обладнання додано.");

            } catch (NumberFormatException ex) {
                showMessage(
                        "Помилка",
                        "Ціна має бути числом, а кількість — цілим числом."
                );
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        editButton.setOnAction(e -> {
            Equipment selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage(
                        "Увага",
                        "Спочатку виберіть обладнання в таблиці."
                );
                return;
            }

            String name = askText(
                    "Редагування",
                    "Назва:",
                    selected.getName()
            );
            if (name == null) return;

            String category = askText(
                    "Редагування",
                    "Категорія:",
                    selected.getCategory()
            );
            if (category == null) return;

            String inventory = askText(
                    "Редагування",
                    "Інвентарний номер:",
                    selected.getInventoryNumber()
            );
            if (inventory == null) return;

            String price = askText(
                    "Редагування",
                    "Ціна за день:",
                    selected.getDailyPrice().toString()
            );
            if (price == null) return;

            String quantity = askText(
                    "Редагування",
                    "Загальна кількість:",
                    selected.getTotalQuantity().toString()
            );
            if (quantity == null) return;

            try {
                int newTotal = Integer.parseInt(quantity.trim());

                int currentlyRented =
                        selected.getTotalQuantity()
                                - selected.getAvailableQuantity();

                int newAvailable = newTotal - currentlyRented;

                if (newAvailable < 0) {
                    showMessage(
                            "Помилка",
                            "Нова кількість менша за кількість обладнання, "
                                    + "яке зараз перебуває в оренді."
                    );
                    return;
                }

                selected.setName(name.trim());
                selected.setCategory(category.trim());
                selected.setInventoryNumber(inventory.trim());
                selected.setDailyPrice(
                        new java.math.BigDecimal(price.trim())
                );
                selected.setTotalQuantity(newTotal);
                selected.setAvailableQuantity(newAvailable);

                ApiClient.put("/equipment", selected);

                refreshButton.fire();
                showMessage("Успіх", "Обладнання оновлено.");

            } catch (NumberFormatException ex) {
                showMessage(
                        "Помилка",
                        "Ціна має бути числом, а кількість — цілим числом."
                );
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            Equipment selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage(
                        "Увага",
                        "Спочатку виберіть обладнання в таблиці."
                );
                return;
            }

            Alert confirmation =
                    new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Видалення обладнання");
            confirmation.setHeaderText(
                    "Видалити " + selected.getName() + "?"
            );
            confirmation.setContentText(
                    "Цю дію не можна скасувати."
            );

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            try {
                ApiClient.delete(
                        "/equipment?id=" + selected.getId()
                );

                refreshButton.fire();
                showMessage("Успіх", "Обладнання видалено.");

            } catch (Exception ex) {
                showMessage(
                        "Помилка видалення",
                        ex.getMessage()
                                + "\nМожливо, обладнання має пов'язані заявки."
                );
            }
        });

        HBox buttons = new HBox(
                10,
                refreshButton,
                addButton,
                editButton,
                deleteButton,
                importButton
        );

        VBox content = new VBox(
                15,
                heading,
                description,
                buttons,
                progressBar,
                table,
                status
        );

        content.setPadding(new Insets(30));
        VBox.setVgrow(table, Priority.ALWAYS);

        root.setCenter(content);

        refreshButton.fire();
    }



    private void showRequests(Label heading, Label description) {
        TableView<RentalRequest> table = new TableView<>();

        TableColumn<RentalRequest, Long> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<RentalRequest, Long> clientColumn =
                new TableColumn<>("ID клієнта");
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientId"));

        TableColumn<RentalRequest, Long> equipmentColumn =
                new TableColumn<>("ID обладнання");
        equipmentColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentId"));

        TableColumn<RentalRequest, LocalDate> startColumn =
                new TableColumn<>("Початок");
        startColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));

        TableColumn<RentalRequest, LocalDate> endColumn =
                new TableColumn<>("Завершення");
        endColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        TableColumn<RentalRequest, Integer> quantityColumn =
                new TableColumn<>("Кількість");
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<RentalRequest, String> statusColumn =
                new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<RentalRequest, Double> priorityColumn =
                new TableColumn<>("Пріоритет");
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priorityIndex"));

        table.getColumns().addAll(
                idColumn, clientColumn, equipmentColumn,
                startColumn, endColumn, quantityColumn,
                statusColumn, priorityColumn
        );

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshButton = new Button("Оновити");
        Button addButton = new Button("Створити заявку");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button approveButton = new Button("Підтвердити");
        Button issueButton = new Button("Видати");
        Button returnButton = new Button("Повернути");
        Label status = new Label();

        refreshButton.setOnAction(e -> {
            try {
                String json = ApiClient.get("/requests");

                List<RentalRequest> requests =
                        ApiClient.getMapper().readValue(
                                json,
                                new TypeReference<List<RentalRequest>>() {}
                        );

                table.getItems().setAll(requests);
                status.setText("Завантажено заявок: " + requests.size());

            } catch (Exception ex) {
                status.setText("Помилка: " + ex.getMessage());
            }
        });

        addButton.setOnAction(e -> {
            try {
                List<Client> clients = ApiClient.getMapper().readValue(
                        ApiClient.get("/clients"),
                        new TypeReference<List<Client>>() {}
                );

                List<Equipment> equipmentList = ApiClient.getMapper().readValue(
                        ApiClient.get("/equipment"),
                        new TypeReference<List<Equipment>>() {}
                );

                if (clients.isEmpty() || equipmentList.isEmpty()) {
                    showMessage("Помилка", "Спочатку додайте клієнтів та обладнання.");
                    return;
                }

                ComboBox<Client> clientBox = new ComboBox<>();
                clientBox.getItems().setAll(clients);
                clientBox.setPromptText("Виберіть клієнта");
                clientBox.setMaxWidth(Double.MAX_VALUE);
                clientBox.setCellFactory(list -> new ListCell<>() {
                    @Override
                    protected void updateItem(Client item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null :
                                item.getId() + " — " + item.getFullName());
                    }
                });
                clientBox.setButtonCell(new ListCell<>() {
                    @Override
                    protected void updateItem(Client item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null :
                                item.getId() + " — " + item.getFullName());
                    }
                });

                ComboBox<Equipment> equipmentBox = new ComboBox<>();
                equipmentBox.getItems().setAll(equipmentList);
                equipmentBox.setPromptText("Виберіть обладнання");
                equipmentBox.setMaxWidth(Double.MAX_VALUE);
                equipmentBox.setCellFactory(list -> new ListCell<>() {
                    @Override
                    protected void updateItem(Equipment item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null :
                                item.getId() + " — " + item.getName()
                                        + " (доступно: " + item.getAvailableQuantity() + ")");
                    }
                });
                equipmentBox.setButtonCell(new ListCell<>() {
                    @Override
                    protected void updateItem(Equipment item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null :
                                item.getId() + " — " + item.getName());
                    }
                });

                DatePicker startDate = new DatePicker(LocalDate.now());
                DatePicker endDate = new DatePicker(LocalDate.now().plusDays(1));

                TextField quantityField = new TextField("1");
                TextField f1Field = new TextField("80");
                TextField f2Field = new TextField("70");
                TextField f3Field = new TextField("60");

                GridPane form = new GridPane();
                form.setHgap(10);
                form.setVgap(10);

                form.addRow(0, new Label("Клієнт:"), clientBox);
                form.addRow(1, new Label("Обладнання:"), equipmentBox);
                form.addRow(2, new Label("Дата початку:"), startDate);
                form.addRow(3, new Label("Дата завершення:"), endDate);
                form.addRow(4, new Label("Кількість:"), quantityField);
                form.addRow(5, new Label("F1:"), f1Field);
                form.addRow(6, new Label("F2:"), f2Field);
                form.addRow(7, new Label("F3:"), f3Field);

                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setTitle("Створення заявки");
                dialog.setHeaderText("Заповніть дані нової заявки");
                dialog.getDialogPane().setContent(form);
                dialog.getDialogPane().getButtonTypes().addAll(
                        ButtonType.OK, ButtonType.CANCEL
                );

                if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                    return;
                }

                Client client = clientBox.getValue();
                Equipment equipment = equipmentBox.getValue();

                if (client == null || equipment == null
                        || startDate.getValue() == null
                        || endDate.getValue() == null) {
                    showMessage("Помилка", "Заповніть усі обов'язкові поля.");
                    return;
                }

                int quantity = Integer.parseInt(quantityField.getText().trim());

                if (quantity <= 0 || quantity > equipment.getAvailableQuantity()) {
                    showMessage("Помилка", "Некоректна кількість або недостатньо обладнання.");
                    return;
                }

                RentalRequest request = new RentalRequest();
                request.setClientId(client.getId());
                request.setEquipmentId(equipment.getId());
                request.setStartDate(startDate.getValue());
                request.setEndDate(endDate.getValue());
                request.setQuantity(quantity);
                request.setF1(Double.parseDouble(f1Field.getText().trim()));
                request.setF2(Double.parseDouble(f2Field.getText().trim()));
                request.setF3(Double.parseDouble(f3Field.getText().trim()));

                ApiClient.post("/requests", request);

                refreshButton.fire();
                showMessage("Успіх", "Заявку створено.");

            } catch (NumberFormatException ex) {
                showMessage("Помилка", "Перевірте числові поля.");
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        editButton.setOnAction(e -> {
            RentalRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Виберіть заявку в таблиці.");
                return;
            }

            if (!"СТВОРЕНО".equals(selected.getStatus())) {
                showMessage("Увага", "Редагувати можна лише створені заявки.");
                return;
            }

            TextInputDialog quantityDialog =
                    new TextInputDialog(selected.getQuantity().toString());
            quantityDialog.setTitle("Редагування заявки");
            quantityDialog.setHeaderText("Зміна кількості обладнання");
            quantityDialog.setContentText("Нова кількість:");

            String value = quantityDialog.showAndWait().orElse(null);
            if (value == null) return;

            try {
                int quantity = Integer.parseInt(value.trim());

                if (quantity <= 0) {
                    showMessage("Помилка", "Кількість повинна бути більшою за нуль.");
                    return;
                }

                selected.setQuantity(quantity);

                ApiClient.put("/requests", selected);

                refreshButton.fire();
                showMessage("Успіх", "Заявку оновлено.");

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            RentalRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Виберіть заявку в таблиці.");
                return;
            }

            if (!"СТВОРЕНО".equals(selected.getStatus())) {
                showMessage("Увага", "Видаляти можна лише створені заявки.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Видалення заявки");
            confirmation.setHeaderText("Видалити заявку №" + selected.getId() + "?");

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            try {
                ApiClient.delete("/requests?id=" + selected.getId());
                refreshButton.fire();
                showMessage("Успіх", "Заявку видалено.");

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });
        approveButton.setOnAction(e -> {
            RentalRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Виберіть заявку в таблиці.");
                return;
            }

            if (!"СТВОРЕНО".equals(selected.getStatus())) {
                showMessage("Увага", "Підтвердити можна лише створену заявку.");
                return;
            }

            try {
                ApiClient.post("/requests?action=approve&id=" + selected.getId());
                refreshButton.fire();
                showMessage("Успіх", "Заявку підтверджено.");
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        issueButton.setOnAction(e -> {
            RentalRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Виберіть заявку в таблиці.");
                return;
            }

            if (!"ПІДТВЕРДЖЕНО".equals(selected.getStatus())) {
                showMessage("Увага", "Видати можна лише підтверджену заявку.");
                return;
            }

            try {
                ApiClient.post("/requests?action=issue&id=" + selected.getId());
                refreshButton.fire();
                showMessage("Успіх", "Обладнання видано.");
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        returnButton.setOnAction(e -> {
            RentalRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Увага", "Виберіть заявку в таблиці.");
                return;
            }

            if (!"ВИДАНО".equals(selected.getStatus())) {
                showMessage("Увага", "Повернути можна лише видане обладнання.");
                return;
            }

            try {
                ApiClient.post("/requests?action=return&id=" + selected.getId());
                refreshButton.fire();
                showMessage("Успіх", "Обладнання повернуто.");
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });
        HBox buttons = new HBox(
                10,
                refreshButton,
                addButton,
                editButton,
                deleteButton,
                approveButton,
                issueButton,
                returnButton
        );

        VBox content = new VBox(
                15, heading, description, buttons, table, status
        );

        content.setPadding(new Insets(30));
        VBox.setVgrow(table, Priority.ALWAYS);

        root.setCenter(content);
        refreshButton.fire();
    }



    private void showContracts(Label heading, Label description) {
        TableView<RentalContract> table = new TableView<>();

        TableColumn<RentalContract, Long> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        TableColumn<RentalContract, Long> requestColumn =
                new TableColumn<>("ID заявки");
        requestColumn.setCellValueFactory(
                new PropertyValueFactory<>("requestId"));

        TableColumn<RentalContract, String> numberColumn =
                new TableColumn<>("Номер договору");
        numberColumn.setCellValueFactory(
                new PropertyValueFactory<>("contractNumber"));

        TableColumn<RentalContract, java.time.LocalDate> dateColumn =
                new TableColumn<>("Дата договору");
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("contractDate"));

        TableColumn<RentalContract, java.math.BigDecimal> priceColumn =
                new TableColumn<>("Загальна ціна");
        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalPrice"));

        table.getColumns().addAll(
                idColumn,
                requestColumn,
                numberColumn,
                dateColumn,
                priceColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        Button addButton = new Button("Створити договір");
        Button editButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button refreshButton = new Button("Оновити список");

        Label status = new Label();

        refreshButton.setOnAction(e -> {
            try {
                String json = ApiClient.get("/contracts");

                List<RentalContract> contracts =
                        ApiClient.getMapper().readValue(
                                json,
                                new TypeReference<List<RentalContract>>() {}
                        );

                table.getItems().setAll(contracts);
                status.setText(
                        "Завантажено договорів: " + contracts.size()
                );

            } catch (Exception ex) {
                status.setText("Помилка: " + ex.getMessage());
            }
        });

        addButton.setOnAction(e -> {
            try {
                String requestIdText = askText(
                        "Новий договір",
                        "Введіть ID підтвердженої заявки:",
                        ""
                );

                if (requestIdText == null) return;

                String priceText = askText(
                        "Новий договір",
                        "Введіть загальну вартість оренди:",
                        ""
                );

                if (priceText == null) return;

                Long requestId = Long.parseLong(requestIdText.trim());
                java.math.BigDecimal price =
                        new java.math.BigDecimal(priceText.trim().replace(",", "."));

                List<RentalContract> contracts = table.getItems();

                int nextNumber = contracts.size() + 1;

                RentalContract contract = new RentalContract();
                contract.setRequestId(requestId);
                contract.setContractNumber(
                        String.format(
                                "RC-%d-%03d",
                                java.time.LocalDate.now().getYear(),
                                nextNumber
                        )
                );
                contract.setContractDate(java.time.LocalDate.now());
                contract.setTotalPrice(price);

                ApiClient.post("/contracts", contract);

                refreshButton.fire();

                showMessage(
                        "Успіх",
                        "Договір успішно створено.\nНомер: "
                                + contract.getContractNumber()
                );

            } catch (NumberFormatException ex) {
                showMessage(
                        "Помилка",
                        "Перевірте правильність ID заявки та вартості."
                );
            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        editButton.setOnAction(e -> {
            RentalContract selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage(
                        "Увага",
                        "Спочатку виберіть договір у таблиці."
                );
                return;
            }

            try {
                String number = askText(
                        "Редагування договору",
                        "Номер договору:",
                        selected.getContractNumber()
                );

                if (number == null) return;

                String dateText = askText(
                        "Редагування договору",
                        "Дата договору (РРРР-ММ-ДД):",
                        selected.getContractDate().toString()
                );

                if (dateText == null) return;

                String priceText = askText(
                        "Редагування договору",
                        "Загальна вартість:",
                        selected.getTotalPrice().toString()
                );

                if (priceText == null) return;

                selected.setContractNumber(number.trim());
                selected.setContractDate(
                        java.time.LocalDate.parse(dateText.trim())
                );
                selected.setTotalPrice(
                        new java.math.BigDecimal(
                                priceText.trim().replace(",", ".")
                        )
                );

                ApiClient.put("/contracts", selected);

                refreshButton.fire();

                showMessage(
                        "Успіх",
                        "Договір успішно оновлено."
                );

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            RentalContract selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage(
                        "Увага",
                        "Спочатку виберіть договір у таблиці."
                );
                return;
            }

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Видалення договору");
            confirmation.setHeaderText(null);
            confirmation.setContentText(
                    "Видалити договір "
                            + selected.getContractNumber() + "?"
            );

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            try {
                ApiClient.delete(
                        "/contracts?id=" + selected.getId()
                );

                refreshButton.fire();

                showMessage(
                        "Успіх",
                        "Договір видалено."
                );

            } catch (Exception ex) {
                showMessage("Помилка", ex.getMessage());
            }
        });

        HBox buttons = new HBox(
                10,
                addButton,
                editButton,
                deleteButton,
                refreshButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(
                15,
                heading,
                description,
                buttons,
                table,
                status
        );

        content.setPadding(new Insets(30));
        VBox.setVgrow(table, Priority.ALWAYS);

        root.setCenter(content);

        refreshButton.fire();
    }


}
