package com.example.finalprojecttodo;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;


public class UserManagement {

    private static final String DB_URL = "jdbc:sqlite:tasks.db";
    // cannot change after finalized

    // Connection object database

    public static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // connect to the sql file

    public static void initialize() {
        String dropTasksTable = "DROP TABLE IF EXISTS tasks;";
        String dropListsTable = "DROP TABLE IF EXISTS lists;";

        String createListsTable = "CREATE TABLE IF NOT EXISTS lists (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL" +
                ");";

        String createTasksTable = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "description TEXT NOT NULL," +
                "created_at TEXT NOT NULL," +
                "deadline TEXT," +
                "tag TEXT," +
                "completed INTEGER NOT NULL DEFAULT 0," +
                "list_id INTEGER," +
                "parent_id INTEGER," +
        "FOREIGN KEY (list_id) REFERENCES lists(id)," +
                "FOREIGN KEY (parent_id) REFERENCES tasks(id)" +
        ");";


        // make b-tree
        // Orange basic commands

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
//            stmt.execute(dropTasksTable);  // Drop dependent table first
//            stmt.execute(dropListsTable);
            stmt.execute(createListsTable);
            stmt.execute(createTasksTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void newList(TaskList tasklist) {
        String listSQL = "INSERT INTO lists (name) VALUES (?);";

        // Statement, SQL command

        try (Connection conn = connect()) {
            assert conn != null;
            try (PreparedStatement pstmt = conn.prepareStatement(listSQL, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, tasklist.getName());
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();

                // Cursor

                if (rs.next()) {
                    int listId = rs.getInt(1);
                    tasklist.setId(listId);

                    for (Task task : tasklist.getTasks()) {
                        task.setListId(listId);
                        insertTask(task);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public static void deleteList(TaskList tasklist) {
        String sql = "DELETE FROM lists WHERE name = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tasklist.getName());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void updateList(TaskList tasklist) {
        String clearOld = "DELETE FROM tasks WHERE list_id = ?";
        String updateTasks = "INSERT INTO tasks (description, created_at, deadline, tag, completed, list_id, parent_id) VALUES (?,?,?,?,?,?,?)";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtDeleteTasks = conn.prepareStatement(clearOld)) {
                pstmtDeleteTasks.setInt(1, tasklist.getId());
                pstmtDeleteTasks.executeUpdate();
            }

            try (PreparedStatement pstmtInsertTask = conn.prepareStatement(updateTasks)) {
                for (Task task : tasklist.getTasks()) {
                    pstmtInsertTask.setString(1, task.getDescription());
                    pstmtInsertTask.setString(2, task.getTime().toString());
                    pstmtInsertTask.setString(3, task.getDeadline() != null ? task.getDeadline().toString() : null);
                    pstmtInsertTask.setString(4, task.getTag() != null ? task.getTag() : null);
                    pstmtInsertTask.setInt(5, task.isCompleted() ? 1 : 0);
                    pstmtInsertTask.setInt(6, tasklist.getId());
                    if (task.getParentId() != -1) {
                        pstmtInsertTask.setInt(7, task.getParentId());
                    } else {
                        pstmtInsertTask.setNull(7, java.sql.Types.INTEGER);
                    }
                    pstmtInsertTask.addBatch();
                }
                pstmtInsertTask.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }




    public static void insertTask(Task task) {
        String sql = "INSERT INTO tasks(description, created_at, deadline, tag, completed, list_id, parent_id) VALUES(?,?,?,?,?,?,?)";

        try (Connection conn = connect()) {
            assert conn != null;
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, task.getDescription());
                pstmt.setString(2, task.getTime().toString());
                pstmt.setString(3, task.getDeadline() != null ? task.getDeadline().toString() : null);
                pstmt.setString(4, task.getTag() != null ? task.getTag() : null);
                pstmt.setInt(5, task.isCompleted() ? 1 : 0);
                pstmt.setInt(6, task.getListId());

                if (task instanceof SubTask) {
                    pstmt.setInt(7, ((SubTask) task).getParent().getId());
                } else {
                    pstmt.setNull(7, java.sql.Types.INTEGER);
                }

                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    task.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public static void deleteTask(String description) {
        String sql = "DELETE FROM tasks WHERE description = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, description);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<TaskList> getAllLists() {
        ArrayList<TaskList> lists = new ArrayList<>();
        String query = "SELECT id, name FROM lists";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                TaskList list = new TaskList();
                list.setId(rs.getInt("id"));
                list.setName(rs.getString("name"));
                lists.add(list);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lists;
    }


    public static ArrayList<Task> getAllTasks(boolean sortByDeadline) {
        ArrayList<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks";

        // adds the order by the clause here v

        if (sortByDeadline) {
            sql += " ORDER BY deadline";
        }

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String description = rs.getString("description");
                LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
                String due = rs.getString("deadline");
                LocalDate deadline = (due != null) ? LocalDate.parse(due) : null;
                String tag = rs.getString("tag");
                int id = rs.getInt("id");
                int listId = rs.getInt("list_id");
                boolean completed = rs.getBoolean("completed");

                Task task = new Task(id, description, createdAt, deadline, tag);
                task.setCompleted(completed);
                task.setListId(listId);
                tasks.add(task);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tasks;
    }

    public static ArrayList<Task> getTasksForList(int listId) {
        ArrayList<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE list_id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, listId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String description = rs.getString("description");
                LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
                String due = rs.getString("deadline");
                LocalDate deadline = (due != null) ? LocalDate.parse(due) : null;
                String tag = rs.getString("tag");
                int id = rs.getInt("id");
                Integer parentId = rs.getObject("parent_id") != null ? rs.getInt("parent_id") : -1;
                boolean completed = rs.getBoolean("completed");

                Task task = new Task(id, description, createdAt, deadline, tag);
                task.setCompleted(completed);
                task.setListId(listId);
                task.setParentId(parentId);
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tasks;
    }




    public static void updateTask(Task task) {
        String query = "UPDATE tasks SET description = ?, deadline = ?, tag = ?, completed = ?, list_id = ?, parent_id = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            // ORDER MATTERS

            pstmt.setString(1, task.getDescription());
            pstmt.setString(2, task.getDeadline() != null ? task.getDeadline().toString() : null);
            pstmt.setString(3, task.getTag() != null ? task.getTag() : null);
            pstmt.setInt(4, task.isCompleted() ? 1 : 0);
            pstmt.setInt(5, task.getListId());
            if (task.getParentId() != -1) {
                pstmt.setInt(6, task.getParentId());
            } else {
                pstmt.setNull(6, java.sql.Types.INTEGER);
            }
            pstmt.setInt(7, task.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }





}
