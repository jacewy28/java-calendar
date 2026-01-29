package com.example.finalprojecttodo;

import java.time.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class HelloController {

    public StackPane mainViewArea;
    public ComboBox<String> taskFilter;
    public Label monthLabel;
    @FXML public GridPane calendarGrid;
    public ComboBox userSelect;
    @FXML public Button monthPrev, monthNext;
    public TextField txtSearch;
    public TextField txtName;

    @FXML private VBox todoPage;
    @FXML private BorderPane calendarPage;
    @FXML DatePicker datePicker;
    public TextField txtInput;
    public Button btnAdd;
    public ListView<Task> lstToDo;
    public ListView<String>  calendarToDo;
    public Calendar calendar = new Calendar();

    private Button[][] btn = new Button[6][7];
    public TaskList taskList = new TaskList();
    InterfaceManager manager = new InterfaceManager();
    UserManagement db = new UserManagement();

    // when reloading, the tags don't show up in the filter

    public void initialize() {
        datePicker.setValue(LocalDate.now());
        taskFilter.getItems().addAll("All", "Sort by Deadline");
        taskFilter.getSelectionModel().selectFirst();
        UserManagement.initialize();
        calendarGrid.setGridLinesVisible(true);
        calendarGrid.setVgap(0);
        calendarGrid.setHgap(0);

        for(TaskList list : UserManagement.getAllLists()){
            userSelect.getItems().add(list.getName());
        }

        txtInput.setOnKeyPressed(event -> {
            if(event.getCode().toString().equals("ENTER") && !txtInput.getText().isEmpty()) {
                addTask();
            }
        });

        lstToDo.setCellFactory(listView -> new ListCell<>() {
            {
                setOnMouseClicked(e -> {
                    if (e.getClickCount() == 2 && !isEmpty()) {
                        Task parent = getItem();
                        if (!(parent instanceof SubTask)) {
                            Dialog<SubTask> dialog = new Dialog<>();
                            dialog.setTitle("New Subtask");
                            dialog.setHeaderText("Add a subtask to: " + parent.getDescription());

                            ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
                            dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

                            TextField descField = new TextField();
                            descField.setPromptText("Subtask description");

                            DatePicker dueDatePicker = new DatePicker();
                            dueDatePicker.setValue(parent.getDeadline());

                            VBox content = new VBox(10, new Label("Description:"), descField,
                                    new Label("Due date:"), dueDatePicker);
                            content.setPadding(new Insets(10));
                            dialog.getDialogPane().setContent(content);

                            dialog.setResultConverter(dialogButton -> {
                                if (dialogButton == addButtonType) {
                                    String desc = descField.getText().trim();
                                    LocalDate dueDate = dueDatePicker.getValue();

                                    if(dueDate.isAfter(parent.getDeadline())){
                                        dueDate = parent.getDeadline();
                                    }

                                    if (!desc.isEmpty()) {
                                        SubTask sub = new SubTask(desc, LocalDateTime.now(), dueDate, parent);

                                        System.out.println(sub.getDeadline());
                                        return sub;
                                    }
                                }
                                return null;
                            });

                            Optional<SubTask> result = dialog.showAndWait();
                            result.ifPresent(sub -> {
                                parent.getDependentTasks().add(sub);
                                taskList.getTasks().add(sub);
                                UserManagement.insertTask(sub);
                                refreshFilter();
                            });
                        }
                    }
                });

            }

            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);

                if (empty || task == null) {
                    setGraphic(null);
                } else {
                    Label lblTask = new Label(((task instanceof SubTask || task.getParentId() != -1)? "↳ " : "")
                            + task.getDescription());

                    LocalDateTime date = task.getTime();
                    DateTimeFormatter formatter =
                            DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    Label lblTime = new Label(date.format(formatter));


                    Label lblDeadline = new Label();

                    System.out.println(task.getDeadline());
                    lblDeadline.setText(task.getDeadline() != null ? "due: " + task.getDeadline().toString() : "no deadline");

                    CheckBox taskCompleteCheckBox = new CheckBox();
                    taskCompleteCheckBox.setSelected(task.isCompleted());

                    TextField tagField = new TextField(
                            task.getTag() != null ? task.getTag() : ""
                    );
                    tagField.setPromptText("Tag");
                    tagField.setPrefWidth(80);

                    Button deleteButton = new Button("Delete");

                    HBox taskBox = new HBox(10,
                            taskCompleteCheckBox,
                            lblTime,
                            lblTask,
                            lblDeadline,
                            tagField,
                            deleteButton
                    );
                    taskBox.setAlignment(Pos.CENTER_LEFT);

                    if (task instanceof SubTask || task.getParentId() != -1) {
                        taskBox.setPadding(new Insets(0, 0, 0, 20));
                    } else {
                        taskBox.setPadding(Insets.EMPTY);
                    }

                    taskCompleteCheckBox.setOnAction(e -> {
                        if (task instanceof SubTask) {
                            SubTask st = (SubTask) task;
                            if (st.canBeCompleted()) {
                                st.markComplete();
                                UserManagement.updateTask(st);
                                UserManagement.updateTask(st.getParent());

                                lstToDo.setItems(null);
                                lstToDo.setItems(FXCollections.observableArrayList(taskList.getTasks()));
                            } else {
                               taskCompleteCheckBox.setSelected(false);
                            }
                        } else {
                            if(task.getDependentTasks().isEmpty()){
                                task.setCompleted(taskCompleteCheckBox.isSelected());
                                UserManagement.updateTask(task);
                                for (TaskList list : UserManagement.getAllLists()) {
                                    if (list.getName().trim()
                                            .equals(txtName.getText().trim())) {
                                        UserManagement.updateList(list);
                                    }
                                }
                            }else{
                                boolean canComplete = true;
                                for(SubTask subtasks : task.getDependentTasks()){
                                    if(!subtasks.isCompleted()){
                                        canComplete = false;
                                    }
                                }
                                if(canComplete){
                                    task.setCompleted(true);
                                    UserManagement.updateTask(task);
                                }else{
                                    taskCompleteCheckBox.setSelected(false);
                                }
                            }

                        }
                        if (task.isCompleted()) {
                            taskBox.setStyle(
                                    "-fx-opacity: 0.5; -fx-text-fill: gray;"
                            );
                        } else {
                            taskBox.setStyle(
                                    "-fx-opacity: 1; -fx-text-fill: black;"
                            );
                        }
                    });

                    if (task.isCompleted()) {
                        setStyle("-fx-opacity: 0.5; -fx-text-fill: gray;");
                    } else {
                        setStyle("");
                    }

                    deleteButton.setOnAction(e -> {
                        getListView().getItems().remove(task);
                        taskList.getTasks().remove(task);
                        db.deleteTask(task.getDescription());
                        db.updateList(taskList);
                        refreshFilter();
                    });

                    tagField.setOnKeyPressed(event -> {
                        if (event.getCode().toString().equals("ENTER")
                                && !task.isCompleted()) {
                            task.setTag(tagField.getText().trim());
                            UserManagement.updateTask(task);
                            refreshFilter();
                        }
                    });

                    setGraphic(taskBox);
                }
            }
        });




        filterItems();
        refreshFilter();

        if(!UserManagement.getAllLists().isEmpty()){
            taskList = UserManagement.getAllLists().getFirst();
            for(Task task : UserManagement.getAllLists().getFirst().getTasks()){
                lstToDo.getItems().add(task);
            }

        }


    }

    public void showTodoList(ActionEvent actionEvent) {
        calendarPage.setVisible(false);
        calendarPage.setManaged(false);
        todoPage.setVisible(true);
        todoPage.setManaged(true);
        calendarToDo.setVisible(false);
    }

    public void addTask(){
        manager.addTask(txtInput, datePicker, lstToDo, taskList);

    }

    public void showCalendar() {
        todoPage.setVisible(false);
        todoPage.setManaged(false);
        calendarPage.setVisible(true);
        calendarPage.setManaged(true);
        calendarGrid.setGridLinesVisible(true);
        calendarToDo.setVisible(true);

        monthLabel.setText(LocalDate.now().getMonth().toString() + " " + calendar.getTime().getYear());
        updateCalendar();
    }

    public void updateCalendar(){
        int month = calendar.getTime().getMonthValue();

        for (int i = 0; i < calendar.updateCalendar(0).length; i++) {
            for (int j = 0; j < calendar.updateCalendar(0)[i].length; j++) {
                EventHandler<ActionEvent> z = event -> {
                    Button clickedButton = (Button) event.getSource();
                    int dayNumber = Integer.parseInt(clickedButton.getText());
                    updateCalendarList(dayNumber);
                };

                btn[i][j] = calendar.updateCalendar(0)[i][j];
                btn[i][j].setOnAction(z);
                calendarGrid.add(btn[i][j], j, i);
            }
        }
        btn = calendar.addTasks(btn, taskList, month);
    }

    public void updateCalendarList(Integer dayNumber) {
        LocalDate clickedDate = calendar.getSelectedDate(dayNumber);

        calendarToDo.getItems().clear();
        for (Task task : taskList.getTasks()) {
            if (task.getDeadline() != null && task.getDeadline().equals(clickedDate)) {
                calendarToDo.getItems().add(task.getDescription());
            }
        }
    }

    public void goNextCalendar(){
        calendarGrid.getChildren().clear();
        btn = calendar.updateCalendar(1);
        for (int i = 0; i < btn.length; i++) {
            for (int j = 0; j < btn[i].length; j++) {
                calendarGrid.add(btn[i][j], j, i);
            }
        }
        monthLabel.setText(calendar.getTime().getMonth().toString() + " " + calendar.getTime().getYear());
        updateCalendar();
    }

    public void goBackCalendar(){
        calendarGrid.getChildren().clear();
        btn = calendar.updateCalendar(-1);
        for (int i = 0; i < btn.length; i++) {
            for (int j = 0; j < btn[i].length; j++) {
                calendarGrid.add(btn[i][j], j, i);
            }
        }
        monthLabel.setText(calendar.getTime().getMonth().toString() + " " + calendar.getTime().getYear());
        updateCalendar();
    }

    @FXML
    private void filterItems() {
        String selectedFilter = taskFilter.getSelectionModel().getSelectedItem();
        lstToDo.getItems().clear();

        ArrayList<Task> filteredTasks = new ArrayList<>(taskList.getTasks());

        if ("Sort by Deadline".equals(selectedFilter)) {
            Sorting sorter = new Sorting();
            sorter.sortByDeadline(filteredTasks);
        }

        if (!"All".equals(selectedFilter) && !"Sort by Deadline".equals(selectedFilter)) {
            filteredTasks.removeIf(task -> task.getTag() == null || !task.getTag().equals(selectedFilter));
        }

        lstToDo.getItems().addAll(filteredTasks);

    }

    public void changeTask(MouseEvent mouseEvent) {
        Task selectedTask = lstToDo.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {


        }
    }

    @FXML
    public void searchTasks(KeyEvent keyEvent) {
        // Grab the *latest* text (after this key was released)
        String search = txtSearch.getText().trim();

        Sorting sorter = new Sorting();
        ArrayList<Task> filtered = sorter.sortByName(taskList.getTasks(), search);

        lstToDo.getItems().setAll(filtered);
    }

    private void refreshFilter() {
        Set<String> tags = new HashSet<>();
        for (Task task : taskList.getTasks()) {
            if (task.getTag() != null && !task.getTag().isEmpty()) {
                tags.add(task.getTag());
            }
        }
        String selectedTag = taskFilter.getSelectionModel().getSelectedItem();
        taskFilter.getItems().clear();
        taskFilter.getItems().addAll("All", "Sort by Deadline");
        taskFilter.getItems().addAll(tags);
        if (selectedTag != null && taskFilter.getItems().contains(selectedTag)) {
            taskFilter.getSelectionModel().select(selectedTag);
        } else {
            taskFilter.getSelectionModel().selectFirst();
        }
    }

    @FXML
    public void addList(ActionEvent actionEvent) {
        String listName = txtName.getText();
        boolean exists = false;

        for (TaskList list : UserManagement.getAllLists()) {
            if (list.getName().equals(listName)) {
                exists = true;
                // inject the current tasks into the DB-backed TaskList
                list.setTasks(taskList.getTasks());
                UserManagement.updateList(list);
            }
        }

        if (!exists) {
            TaskList newTasks = new TaskList();
            newTasks.setName(listName);
            newTasks.setTasks(taskList.getTasks());
            UserManagement.newList(newTasks);

            userSelect.getItems().clear();
            for (TaskList l : UserManagement.getAllLists()) {
                userSelect.getItems().add(l.getName());
            }
        }


        refreshFilter();

    }



    public void deleteList(ActionEvent actionEvent) {
        String selected = userSelect.getSelectionModel().getSelectedItem().toString();


        for(TaskList list: UserManagement.getAllLists()){
            if(list.getName().equals(selected)){
                UserManagement.deleteList(list);
            }
        }

        lstToDo.getItems().clear();
        userSelect.getItems().clear();
        for(TaskList list : UserManagement.getAllLists()){
            userSelect.getItems().add(list.getName());
        }

        userSelect.getSelectionModel().selectFirst();


    }

    public void loadUser(ActionEvent actionEvent) {

        String selected = (String) userSelect.getSelectionModel().getSelectedItem();
        if (selected == null){
            return;
        }

        lstToDo.getItems().clear();

        for (TaskList list : UserManagement.getAllLists()) {

            if (list.getName().trim().equals(selected.trim())) {

                ArrayList<Task> newTasks = UserManagement.getTasksForList(list.getId());
                System.out.println("Number of tasks: " + newTasks.size());


                txtName.setText(list.getName());
                taskList = list;
                taskList.setTasks(newTasks);

                for (Task task : newTasks) {

                        lstToDo.getItems().add(task);
                    System.out.println("Added task: " + task.getDescription());
                    System.out.println(task instanceof SubTask);
                }

            }
        }


        refreshFilter();

    }


}
