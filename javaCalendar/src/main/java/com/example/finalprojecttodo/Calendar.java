package com.example.finalprojecttodo;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.ArrayList;


public class Calendar {



    private LocalDate time = LocalDate.now();
    private TaskList allTasks = new TaskList();
    private LocalDate selectedDate = LocalDate.now();


    public Calendar() {

    }

    public ArrayList<String> getTasksForDate(LocalDate date) {

        // make a method in the user management class that returns an array of tasks based off the inputed date
        return null;
    }



    public LocalDate getTime() {
        return time;
    }

    public LocalDate getSelectedDate(Integer date) {

        int difference;

        if(date > time.getDayOfMonth()){
            difference = date - time.getDayOfMonth();
            selectedDate = time.plusDays(difference);

        }else if(date < time.getDayOfMonth()){
            difference = time.getDayOfMonth() - date;
            selectedDate = time.minusDays(difference);
        }else{
            selectedDate = time;
        }


        return selectedDate; }


    public Button[][] addTasks(Button[][] btns, TaskList tasks, int month) {
        for (Task task : tasks.getTasks()) {
            LocalDate deadline = task.getDeadline();
            if (deadline != null && deadline.getMonthValue() == month) {
                int day = deadline.getDayOfMonth();

                for (Button[] btn : btns) {
                    for (int j = 0; j < btn.length; j++) {
                        Button button = btn[j];

                        if (!button.getText().isEmpty()) {
                            if (Integer.parseInt(button.getText()) == day) {
                                button.setStyle("-fx-background-color: #a3d885;");
                            }
                        }
                    }
                }
            }
        }
        return btns;
    }


    public Button[][] updateCalendar(int direction) {

        Button[][] calendarGrid = new Button[6][7];
        if(direction > 0){
            time = time.plusMonths(1);
        }else if(direction <0){
            time = time.minusMonths(1);
        }
        // calculate if leap year

        LocalDate firstOfMonth = time.withDayOfMonth(1);
        int start = firstOfMonth.getDayOfWeek().getValue();
        int totalDays = time.getMonth().length(!time.isLeapYear());

        int days = 1;
        for (int i = 0; i < calendarGrid.length; i++) {
            for (int j = 0; j < calendarGrid[0].length; j++) {
                Button dayButton = new Button();
                int calendarIndex = i * 7 + j + 1;

                if (calendarIndex >= start && days <= totalDays) {
                    dayButton.setText(String.valueOf(days));
                    dayButton.setDisable(false);
                    days++;
                } else {
                    dayButton.setText("");
                    dayButton.setDisable(true);
                }

                EventHandler<ActionEvent> z = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent event) {
                        Button clickedButton = (Button) event.getSource();

                        if (!clickedButton.getText().isEmpty()) {
                            int dayNumber = Integer.parseInt(clickedButton.getText());

                            selectedDate = time.withDayOfMonth(dayNumber);

                            Integer row = GridPane.getRowIndex(clickedButton);
                            Integer col = GridPane.getColumnIndex(clickedButton);
                            System.out.println("x: " + col + " y: " + row);

                        }
                    }
                };


                dayButton.setOnAction(z);

                dayButton.setPrefHeight(80);
                dayButton.setPrefWidth(80);

                calendarGrid[i][j] = dayButton;

            }
        }

        return calendarGrid;
    }


}
