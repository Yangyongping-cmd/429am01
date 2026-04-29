package com.miniflow.storage;

import com.miniflow.model.FavoritePhrase;
import com.miniflow.model.ScheduleItem;
import com.miniflow.model.TodoItem;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_NAME = "miniflow.db";
    private static final String DB_PATH = System.getProperty("user.home") + File.separator + ".miniflow";
    
    private static DatabaseManager instance;
    private Connection connection;
    
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    private DatabaseManager() {
        try {
            initializeDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    private void initializeDatabase() throws SQLException {
        File dbDir = new File(DB_PATH);
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
        
        String url = "jdbc:sqlite:" + DB_PATH + File.separator + DB_NAME;
        connection = DriverManager.getConnection(url);
        
        createTables();
        insertDefaultData();
    }
    
    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            String createTodoTable = "CREATE TABLE IF NOT EXISTS todos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "content TEXT NOT NULL," +
                    "completed INTEGER DEFAULT 0," +
                    "create_time TEXT NOT NULL," +
                    "complete_time TEXT," +
                    "priority INTEGER DEFAULT 2)";
            stmt.execute(createTodoTable);
            
            String createScheduleTable = "CREATE TABLE IF NOT EXISTS schedules (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "date TEXT NOT NULL," +
                    "time TEXT," +
                    "completed INTEGER DEFAULT 0)";
            stmt.execute(createScheduleTable);
            
            String createPhrasesTable = "CREATE TABLE IF NOT EXISTS phrases (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "content TEXT NOT NULL," +
                    "category TEXT DEFAULT '默认'," +
                    "create_time TEXT NOT NULL)";
            stmt.execute(createPhrasesTable);
        }
    }
    
    private void insertDefaultData() throws SQLException {
        String checkPhrases = "SELECT COUNT(*) FROM phrases";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkPhrases)) {
            if (rs.next() && rs.getInt(1) == 0) {
                insertDefaultPhrases();
            }
        }
    }
    
    private void insertDefaultPhrases() {
        String[] defaultPhrases = {
                "收到，谢谢！",
                "好的，我稍后处理。",
                "请稍等，我确认一下。",
                "非常感谢您的帮助！",
                "您好，有什么可以帮您的？",
                "抱歉让您久等了。",
                "没问题，我会尽快完成。",
                "感谢您的反馈！"
        };
        
        for (String phrase : defaultPhrases) {
            addPhrase(new FavoritePhrase(phrase));
        }
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<TodoItem> getAllTodos() {
        List<TodoItem> todos = new ArrayList<>();
        String sql = "SELECT * FROM todos ORDER BY priority DESC, create_time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TodoItem todo = new TodoItem();
                todo.setId(rs.getInt("id"));
                todo.setContent(rs.getString("content"));
                todo.setCompleted(rs.getInt("completed") == 1);
                todo.setPriority(rs.getInt("priority"));
                
                String createTimeStr = rs.getString("create_time");
                if (createTimeStr != null) {
                    todo.setCreateTime(LocalDateTime.parse(createTimeStr, dateTimeFormatter));
                }
                
                String completeTimeStr = rs.getString("complete_time");
                if (completeTimeStr != null) {
                    todo.setCompleteTime(LocalDateTime.parse(completeTimeStr, dateTimeFormatter));
                }
                
                todos.add(todo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return todos;
    }
    
    public boolean addTodo(TodoItem todo) {
        String sql = "INSERT INTO todos (content, completed, create_time, priority) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, todo.getContent());
            pstmt.setInt(2, todo.isCompleted() ? 1 : 0);
            pstmt.setString(3, todo.getCreateTime().format(dateTimeFormatter));
            pstmt.setInt(4, todo.getPriority());
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateTodo(TodoItem todo) {
        String sql = "UPDATE todos SET content = ?, completed = ?, priority = ?, complete_time = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, todo.getContent());
            pstmt.setInt(2, todo.isCompleted() ? 1 : 0);
            pstmt.setInt(3, todo.getPriority());
            
            if (todo.isCompleted() && todo.getCompleteTime() != null) {
                pstmt.setString(4, todo.getCompleteTime().format(dateTimeFormatter));
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }
            
            pstmt.setInt(5, todo.getId());
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteTodo(int id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<ScheduleItem> getSchedulesByDate(LocalDate date) {
        List<ScheduleItem> schedules = new ArrayList<>();
        String sql = "SELECT * FROM schedules WHERE date = ? ORDER BY time ASC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, date.format(dateFormatter));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ScheduleItem schedule = new ScheduleItem();
                    schedule.setId(rs.getInt("id"));
                    schedule.setTitle(rs.getString("title"));
                    schedule.setDescription(rs.getString("description"));
                    schedule.setCompleted(rs.getInt("completed") == 1);
                    
                    String dateStr = rs.getString("date");
                    if (dateStr != null) {
                        schedule.setDate(LocalDate.parse(dateStr, dateFormatter));
                    }
                    
                    String timeStr = rs.getString("time");
                    if (timeStr != null) {
                        schedule.setTime(LocalTime.parse(timeStr, timeFormatter));
                    }
                    
                    schedules.add(schedule);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return schedules;
    }
    
    public List<ScheduleItem> getAllSchedules() {
        List<ScheduleItem> schedules = new ArrayList<>();
        String sql = "SELECT * FROM schedules ORDER BY date DESC, time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ScheduleItem schedule = new ScheduleItem();
                schedule.setId(rs.getInt("id"));
                schedule.setTitle(rs.getString("title"));
                schedule.setDescription(rs.getString("description"));
                schedule.setCompleted(rs.getInt("completed") == 1);
                
                String dateStr = rs.getString("date");
                if (dateStr != null) {
                    schedule.setDate(LocalDate.parse(dateStr, dateFormatter));
                }
                
                String timeStr = rs.getString("time");
                if (timeStr != null) {
                    schedule.setTime(LocalTime.parse(timeStr, timeFormatter));
                }
                
                schedules.add(schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return schedules;
    }
    
    public boolean addSchedule(ScheduleItem schedule) {
        String sql = "INSERT INTO schedules (title, description, date, time, completed) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, schedule.getTitle());
            pstmt.setString(2, schedule.getDescription());
            pstmt.setString(3, schedule.getDate().format(dateFormatter));
            
            if (schedule.getTime() != null) {
                pstmt.setString(4, schedule.getTime().format(timeFormatter));
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }
            
            pstmt.setInt(5, schedule.isCompleted() ? 1 : 0);
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateSchedule(ScheduleItem schedule) {
        String sql = "UPDATE schedules SET title = ?, description = ?, date = ?, time = ?, completed = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, schedule.getTitle());
            pstmt.setString(2, schedule.getDescription());
            pstmt.setString(3, schedule.getDate().format(dateFormatter));
            
            if (schedule.getTime() != null) {
                pstmt.setString(4, schedule.getTime().format(timeFormatter));
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }
            
            pstmt.setInt(5, schedule.isCompleted() ? 1 : 0);
            pstmt.setInt(6, schedule.getId());
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteSchedule(int id) {
        String sql = "DELETE FROM schedules WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<FavoritePhrase> getAllPhrases() {
        List<FavoritePhrase> phrases = new ArrayList<>();
        String sql = "SELECT * FROM phrases ORDER BY create_time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                FavoritePhrase phrase = new FavoritePhrase();
                phrase.setId(rs.getInt("id"));
                phrase.setContent(rs.getString("content"));
                phrase.setCategory(rs.getString("category"));
                
                String createTimeStr = rs.getString("create_time");
                if (createTimeStr != null) {
                    phrase.setCreateTime(LocalDateTime.parse(createTimeStr, dateTimeFormatter));
                }
                
                phrases.add(phrase);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return phrases;
    }
    
    public List<FavoritePhrase> getPhrasesByCategory(String category) {
        List<FavoritePhrase> phrases = new ArrayList<>();
        String sql = "SELECT * FROM phrases WHERE category = ? ORDER BY create_time ASC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FavoritePhrase phrase = new FavoritePhrase();
                    phrase.setId(rs.getInt("id"));
                    phrase.setContent(rs.getString("content"));
                    phrase.setCategory(rs.getString("category"));
                    
                    String createTimeStr = rs.getString("create_time");
                    if (createTimeStr != null) {
                        phrase.setCreateTime(LocalDateTime.parse(createTimeStr, dateTimeFormatter));
                    }
                    
                    phrases.add(phrase);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return phrases;
    }
    
    public boolean addPhrase(FavoritePhrase phrase) {
        String sql = "INSERT INTO phrases (content, category, create_time) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, phrase.getContent());
            pstmt.setString(2, phrase.getCategory());
            pstmt.setString(3, phrase.getCreateTime().format(dateTimeFormatter));
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deletePhrase(int id) {
        String sql = "DELETE FROM phrases WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM phrases ORDER BY category";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return categories;
    }
}
