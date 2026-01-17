package com.example.expensemanager.controllers;

import com.example.expensemanager.models.ExpenseRecord;
import com.example.expensemanager.models.IncomeRecord;
import backend.BackendBridge;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class IncomeExpenseController implements Initializable {

    @FXML private TextField incomeSourceField, incomeAmountField;
    @FXML private TextField expenseNameField, expenseAmountField;
    @FXML private DatePicker expenseDatePicker;
    @FXML private ComboBox<String> categoryBox;

    @FXML private TableView<IncomeRecord> incomeTable;
    @FXML private TableColumn<IncomeRecord, String> colIncomeSource, colIncomeAmount;
    @FXML private TableColumn<IncomeRecord, Void> colIncomeActions;

    @FXML private TableView<ExpenseRecord> expenseTable;
    @FXML private TableColumn<ExpenseRecord, String> colExpName, colExpAmount, colExpDate, colExpCategory;
    @FXML private TableColumn<ExpenseRecord, Void> colExpActions;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup Income Table
        colIncomeSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colIncomeAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        setupIncomeActionsColumn();
        incomeTable.setItems(BackendBridge.getFrontendIncomeRecords());

        // Setup Expense Table
        colExpName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colExpAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colExpDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colExpCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        setupExpenseActionsColumn();
        expenseTable.setItems(BackendBridge.getFrontendExpenseRecords());

        categoryBox.setItems(BackendBridge.getCategories());

        // Set default date to today
        expenseDatePicker.setValue(LocalDate.now());
    }

    private void setupIncomeActionsColumn() {
        colIncomeActions.setCellFactory(new Callback<TableColumn<IncomeRecord, Void>, TableCell<IncomeRecord, Void>>() {
            @Override
            public TableCell<IncomeRecord, Void> call(final TableColumn<IncomeRecord, Void> param) {
                return new TableCell<IncomeRecord, Void>() {
                    private final HBox buttonsBox = new HBox(5);
                    private final Button editBtn = new Button("✏️");
                    private final Button deleteBtn = new Button("🗑️");

                    {
                        editBtn.getStyleClass().add("icon-button-edit");
                        deleteBtn.getStyleClass().add("icon-button-delete");

                        editBtn.setOnAction(event -> {
                            IncomeRecord income = getTableView().getItems().get(getIndex());
                            editIncome(income);
                        });

                        deleteBtn.setOnAction(event -> {
                            IncomeRecord income = getTableView().getItems().get(getIndex());
                            deleteIncome(income);
                        });

                        buttonsBox.getChildren().addAll(editBtn, deleteBtn);
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(buttonsBox);
                        }
                    }
                };
            }
        });
    }

    private void setupExpenseActionsColumn() {
        colExpActions.setCellFactory(new Callback<TableColumn<ExpenseRecord, Void>, TableCell<ExpenseRecord, Void>>() {
            @Override
            public TableCell<ExpenseRecord, Void> call(final TableColumn<ExpenseRecord, Void> param) {
                return new TableCell<ExpenseRecord, Void>() {
                    private final HBox buttonsBox = new HBox(5);
                    private final Button editBtn = new Button("✏️");
                    private final Button deleteBtn = new Button("🗑️");

                    {
                        editBtn.getStyleClass().add("icon-button-edit");
                        deleteBtn.getStyleClass().add("icon-button-delete");

                        editBtn.setOnAction(event -> {
                            ExpenseRecord expense = getTableView().getItems().get(getIndex());
                            editExpense(expense);
                        });

                        deleteBtn.setOnAction(event -> {
                            ExpenseRecord expense = getTableView().getItems().get(getIndex());
                            deleteExpense(expense);
                        });

                        buttonsBox.getChildren().addAll(editBtn, deleteBtn);
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(buttonsBox);
                        }
                    }
                };
            }
        });
    }

    private void editIncome(IncomeRecord income) {
        // Create dialog for editing
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Income");
        dialog.setHeaderText("Edit Income Details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField sourceField = new TextField(income.getSource());
        TextField amountField = new TextField(income.getAmount().replace("Rs ", "").replace(",", ""));
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField descriptionField = new TextField("");

        grid.add(new Label("Source:"), 0, 0);
        grid.add(sourceField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Date:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String newSource = sourceField.getText().trim();
                    double newAmount = Double.parseDouble(amountField.getText().trim());

                    // Update using backend
                    BackendBridge.updateIncome(income.getSource(), newSource, newAmount,
                            datePicker.getValue(), descriptionField.getText());

                    // Refresh table
                    incomeTable.setItems(BackendBridge.getFrontendIncomeRecords());
                    showAlert("Success", "Income updated successfully!");
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter a valid amount");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void editExpense(ExpenseRecord expense) {
        // Create dialog for editing
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Expense");
        dialog.setHeaderText("Edit Expense Details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField nameField = new TextField(expense.getName());
        TextField amountField = new TextField(expense.getAmount().replace("Rs ", "").replace(",", ""));
        DatePicker datePicker;
        try {
            datePicker = new DatePicker(LocalDate.parse(expense.getDate()));
        } catch (Exception e) {
            datePicker = new DatePicker(LocalDate.now());
        }

        ComboBox<String> categoryBox = new ComboBox<>(BackendBridge.getCategories());
        categoryBox.setValue(expense.getCategory());
        TextField descriptionField = new TextField("");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Date:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryBox, 1, 3);
        grid.add(new Label("Description:"), 0, 4);
        grid.add(descriptionField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // Create final variables for use in lambda
        final TextField finalNameField = nameField;
        final TextField finalAmountField = amountField;
        final DatePicker finalDatePicker = datePicker;
        final ComboBox<String> finalCategoryBox = categoryBox;
        final TextField finalDescriptionField = descriptionField;
        final ExpenseRecord finalExpense = expense;

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String newName = finalNameField.getText().trim();
                    double newAmount = Double.parseDouble(finalAmountField.getText().trim());
                    String newCategory = finalCategoryBox.getValue();

                    if (newCategory == null) {
                        showAlert("Error", "Please select a category");
                        return null;
                    }

                    // Update using backend
                    BackendBridge.updateExpense(finalExpense.getName(), newName, newAmount,
                            finalDatePicker.getValue(), newCategory,
                            finalDescriptionField.getText());

                    // Refresh table
                    expenseTable.setItems(BackendBridge.getFrontendExpenseRecords());
                    showAlert("Success", "Expense updated successfully!");
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter a valid amount");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteIncome(IncomeRecord income) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Income Record");
        confirmation.setContentText("Are you sure you want to delete this income record?\n" +
                "Source: " + income.getSource() + "\n" +
                "Amount: " + income.getAmount());

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                BackendBridge.deleteIncome(income.getSource());
                incomeTable.setItems(BackendBridge.getFrontendIncomeRecords());
                showAlert("Deleted", "Income record deleted successfully!");
            }
        });
    }

    private void deleteExpense(ExpenseRecord expense) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Expense Record");
        confirmation.setContentText("Are you sure you want to delete this expense record?\n" +
                "Name: " + expense.getName() + "\n" +
                "Amount: " + expense.getAmount() + "\n" +
                "Category: " + expense.getCategory());

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                BackendBridge.deleteExpense(expense.getName());
                expenseTable.setItems(BackendBridge.getFrontendExpenseRecords());
                showAlert("Deleted", "Expense record deleted successfully!");
            }
        });
    }

    @FXML
    private void saveIncome() {
        String source = incomeSourceField.getText().trim();
        String amount = incomeAmountField.getText().trim();

        if (source.isEmpty() || amount.isEmpty()) {
            showAlert("Error", "Please fill all income fields");
            return;
        }

        try {
            double amountValue = Double.parseDouble(amount);

            // Add income using backend
            BackendBridge.addIncome(source, amountValue, LocalDate.now(), "");

            // Refresh table
            incomeTable.setItems(BackendBridge.getFrontendIncomeRecords());

            // Clear fields
            incomeSourceField.clear();
            incomeAmountField.clear();

            showAlert("Success", "Income saved successfully!");

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid amount");
        }
    }

    @FXML
    private void saveExpense() {
        String name = expenseNameField.getText().trim();
        String amount = expenseAmountField.getText().trim();
        LocalDate date = expenseDatePicker.getValue();
        String category = categoryBox.getValue();

        if (name.isEmpty() || amount.isEmpty() || category == null) {
            showAlert("Error", "Please fill all expense fields");
            return;
        }

        try {
            double amountValue = Double.parseDouble(amount);

            // Add expense using backend
            BackendBridge.addExpense(name, amountValue, date != null ? date : LocalDate.now(), category, "");

            // Refresh table
            expenseTable.setItems(BackendBridge.getFrontendExpenseRecords());

            // Clear fields
            expenseNameField.clear();
            expenseAmountField.clear();
            expenseDatePicker.setValue(LocalDate.now());
            categoryBox.getSelectionModel().clearSelection();

            showAlert("Success", "Expense saved successfully!");

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid amount");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void refreshTables() {
        BackendBridge.refreshAllData();
        incomeTable.setItems(BackendBridge.getFrontendIncomeRecords());
        expenseTable.setItems(BackendBridge.getFrontendExpenseRecords());
        showAlert("Refreshed", "Tables refreshed successfully!");
    }
}