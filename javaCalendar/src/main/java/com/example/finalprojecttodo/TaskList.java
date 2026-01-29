package com.example.finalprojecttodo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class TaskList {

    private String name;
    private ArrayList<Task> tasks = new ArrayList<>();
    private int id;

    public TaskList() {
    }


    public ArrayList<Task> getTasks() { return tasks; }
    public void setTasks(ArrayList<Task> tasks) { this.tasks = tasks; }

    public String getName(){ return name; }
    public void setName(String name){ this.name = name; }
    public int getId(){ return id; }
    public void setId(int id){ this.id = id; }
    public void addTask(Task task) { tasks.add(task); }
    public void removeTask(Task task) {
        tasks.remove(task);
    }



}
