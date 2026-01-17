module com.example.expensemanager {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.expensemanager to javafx.fxml;
    exports com.example.expensemanager;
    exports com.example.expensemanager.controllers;
    opens com.example.expensemanager.controllers to javafx.fxml;
    exports com.example.expensemanager.models;
    opens com.example.expensemanager.models to javafx.fxml;
}