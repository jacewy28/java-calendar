package com.example.finalprojecttodo;


import java.time.LocalDate;
import java.time.LocalDateTime;

public class SubTask extends Task {
    private Task parent;
    private String description;
    private boolean isCompleted;
    private LocalDate deadline = LocalDate.now();
    private LocalDateTime timeMade = LocalDateTime.now();
    private int id;

    public SubTask(String description, LocalDateTime createdTime, LocalDate deadline, Task parent) {
        super(description, createdTime, deadline);
        this.deadline = deadline;
        this.description = description;
        this.parent = parent;
    }

    public Task getParent() {
        return parent;
    }

    public boolean canBeCompleted() {
        return !parent.isCompleted();
    }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTime() {
        return timeMade;
    }

    public String getTag(){ return super.getTag(); }
    public int getId() { return id; }
    public LocalDate getDeadline() { return deadline; }


    public void markComplete() {
        if (canBeCompleted()) {
            isCompleted = true;
            if(deadline.isBefore(parent.getDeadline()) && parent.getDeadline().isAfter(LocalDate.now())){
                parent.setDeadline(deadline);
                UserManagement.updateTask(parent);
                UserManagement.updateTask(this);
            }
        } else {
            System.out.println("Cannot complete subtask: parent task already completed.");
        }
    }

}
