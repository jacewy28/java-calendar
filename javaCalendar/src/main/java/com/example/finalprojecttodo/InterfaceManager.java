package com.example.finalprojecttodo;

import javafx.scene.control.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InterfaceManager {

    public InterfaceManager() {
    }

    public void addTask(TextField txtInput, DatePicker datePicker, ListView<Task> lstToDo, TaskList taskList) {
        String taskText = txtInput.getText().trim();
        if (!taskText.isEmpty()) {
            LocalDateTime currentTime = LocalDateTime.now();
            LocalDate deadline = datePicker.getValue();

            if(deadline.isBefore(LocalDate.now())){
                deadline = LocalDate.now();
            }

            Task task = new Task(taskText, currentTime, deadline);
            taskList.addTask(task);
            lstToDo.getItems().add(task);

            UserManagement.insertTask(task);

            txtInput.clear();
            datePicker.setValue(LocalDate.now());
        }
    }
}
