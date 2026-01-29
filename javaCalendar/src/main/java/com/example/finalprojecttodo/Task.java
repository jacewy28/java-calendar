package com.example.finalprojecttodo;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Task {
    private final IntegerProperty id = new SimpleIntegerProperty(-1);
    private final StringProperty description = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> timeMade = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> deadline = new SimpleObjectProperty<>();
    private final StringProperty tag = new SimpleStringProperty("");
    private final BooleanProperty isCompleted = new SimpleBooleanProperty(false);

    private ArrayList<SubTask> dependentTasks = new ArrayList<>();
    private Task prerequisiteTask;

    private int listId; // Add this field if it doesn't exist
    private int parentId = -1;


    public Task(int id, String description, LocalDateTime time, LocalDate deadline, String tag) {
        this.id.set(id);
        this.description.set(description);
        this.timeMade.set(time);
        this.deadline.set(deadline);
        this.tag.set(tag);

    }

    public Task(String description, LocalDateTime createdTime, LocalDate dueDate) {
        this(-1, description, createdTime, dueDate, null);
    }


    public Task() {}

    public int getParentId(){
        return parentId;
    }
    public void setParentId(int parentId){ this.parentId = parentId; }

    public void setListId(int id) {
        this.listId = id;
    }

    public int getListId() {
        return listId;
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getDescription() { return description.get(); }

    public LocalDateTime getTime() { return timeMade.get(); }

    public LocalDate getDeadline() { return deadline.get(); }
    public void setDeadline(LocalDate deadline) { this.deadline.set(deadline); }

    public String getTag() { return tag.get(); }
    public void setTag(String tag) { this.tag.set(tag); }

    public boolean isCompleted() { return isCompleted.get(); }
    public void setCompleted(boolean completed) { this.isCompleted.set(completed); }
    public BooleanProperty getIsCompleted() { return isCompleted; }

    public ArrayList<SubTask> getDependentTasks() { return dependentTasks; }

}
