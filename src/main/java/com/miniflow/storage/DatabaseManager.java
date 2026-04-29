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
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final String DB_NAME = "miniflow.db";
    private static final String DB_PATH = System.getProperty("user.home") + File.separator + ".miniflow";
    
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;
    private Connection connection;
    private final Object connectionLock = new Object();
    
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    private DatabaseManager() {
        initializeDatabase();
        registerShutdownHook();
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        synchronized (connectionLock) {
            try {
                File dbDir = new File(DB_PATH);
                if (!dbDir.exists()) {
                    boolean created = dbDir.mkdirs();
                    if (!created) {
                        LOGGER.warning("无法创建数据库目录: " + DB_PATH);
                    }
                }
                
                String url = "jdbc:sqlite:" + DB_PATH + File.separator + DB_NAME;
                connection = DriverManager.getConnection(url);
                
                if (connection != null) {
                    createTables();
                    insertDefaultData();
                    LOGGER.info("数据库初始化成功");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "数据库初始化失败", e);
            }
        }
    }
    
    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                close();
            }
        }, "Miniflow-DB-Shutdown-Hook"));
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
        synchronized (connectionLock) {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    LOGGER.info("数据库连接已关闭");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "关闭数据库连接失败", e);
            }
        }
    }
    
    private void ensureConnection() {
        synchronized (connectionLock) {
            try {
                if (connection == null || connection.isClosed()) {
                    String url = "jdbc:sqlite:" + DB_PATH + File.separator + DB_NAME;
                    connection = DriverManager.getConnection(url);
                    LOGGER.info("重新建立数据库连接");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "无法重新建立数据库连接", e);
            }
        }
    }
    
    public List<TodoItem> getAllTodos() {
        List<TodoItem> todos = new ArrayList<>();
        String sql = "SELECT * FROM todos ORDER BY priority DESC, create_time ASC";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    todos.add(mapResultSetToTodo(rs));
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "获取所有待办事项失败", e);
            }
        }
        
        return todos;
    }
    
    public TodoItem getTodoById(int id) {
        String sql = "SELECT * FROM todos WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToTodo(rs);
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "按ID获取待办事项失败，ID: " + id, e);
            }
        }
        
        return null;
    }
    
    private TodoItem mapResultSetToTodo(ResultSet rs) throws SQLException {
        TodoItem todo = new TodoItem();
        todo.setId(rs.getInt("id"));
        todo.setContent(rs.getString("content"));
        todo.setCompleted(rs.getInt("completed") == 1);
        todo.setPriority(rs.getInt("priority"));
        
        String createTimeStr = rs.getString("create_time");
        if (createTimeStr != null && !createTimeStr.isEmpty()) {
            try {
                todo.setCreateTime(LocalDateTime.parse(createTimeStr, dateTimeFormatter));
            } catch (Exception e) {
                todo.setCreateTime(LocalDateTime.now());
            }
        }
        
        String completeTimeStr = rs.getString("complete_time");
        if (completeTimeStr != null && !completeTimeStr.isEmpty()) {
            try {
                todo.setCompleteTime(LocalDateTime.parse(completeTimeStr, dateTimeFormatter));
            } catch (Exception e) {
                todo.setCompleteTime(null);
            }
        }
        
        return todo;
    }
    
    public boolean addTodo(TodoItem todo) {
        if (todo == null || todo.getContent() == null || todo.getContent().trim().isEmpty()) {
            LOGGER.warning("添加待办事项失败：内容为空");
            return false;
        }
        
        String sql = "INSERT INTO todos (content, completed, create_time, priority) VALUES (?, ?, ?, ?)";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, todo.getContent());
                pstmt.setInt(2, todo.isCompleted() ? 1 : 0);
                pstmt.setString(3, todo.getCreateTime().format(dateTimeFormatter));
                pstmt.setInt(4, todo.getPriority());
                
                pstmt.executeUpdate();
                LOGGER.info("添加待办事项成功: " + todo.getContent());
                return true;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "添加待办事项失败", e);
                return false;
            }
        }
    }
    
    public boolean updateTodo(TodoItem todo) {
        if (todo == null) {
            LOGGER.warning("更新待办事项失败：对象为空");
            return false;
        }
        
        String sql = "UPDATE todos SET content = ?, completed = ?, priority = ?, complete_time = ? WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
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
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    LOGGER.info("更新待办事项成功，ID: " + todo.getId());
                    return true;
                }
                return false;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "更新待办事项失败，ID: " + todo.getId(), e);
                return false;
            }
        }
    }
    
    public boolean deleteTodo(int id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    LOGGER.info("删除待办事项成功，ID: " + id);
                    return true;
                }
                return false;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "删除待办事项失败，ID: " + id, e);
                return false;
            }
        }
    }
    
    public List<ScheduleItem> getSchedulesByDate(LocalDate date) {
        List<ScheduleItem> schedules = new ArrayList<>();
        String sql = "SELECT * FROM schedules WHERE date = ? ORDER BY time ASC";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, date.format(dateFormatter));
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        schedules.add(mapResultSetToSchedule(rs));
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "按日期获取日程失败，日期: " + date, e);
            }
        }
        
        return schedules;
    }
    
    public ScheduleItem getScheduleById(int id) {
        String sql = "SELECT * FROM schedules WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToSchedule(rs);
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "按ID获取日程失败，ID: " + id, e);
            }
        }
        
        return null;
    }
    
    private ScheduleItem mapResultSetToSchedule(ResultSet rs) throws SQLException {
        ScheduleItem schedule = new ScheduleItem();
        schedule.setId(rs.getInt("id"));
        schedule.setTitle(rs.getString("title"));
        schedule.setDescription(rs.getString("description"));
        schedule.setCompleted(rs.getInt("completed") == 1);
        
        String dateStr = rs.getString("date");
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                schedule.setDate(LocalDate.parse(dateStr, dateFormatter));
            } catch (Exception e) {
                schedule.setDate(LocalDate.now());
            }
        }
        
        String timeStr = rs.getString("time");
        if (timeStr != null && !timeStr.isEmpty()) {
            try {
                schedule.setTime(LocalTime.parse(timeStr, timeFormatter));
            } catch (Exception e) {
                schedule.setTime(null);
            }
        }
        
        return schedule;
    }
    
    public List<ScheduleItem> getAllSchedules() {
        List<ScheduleItem> schedules = new ArrayList<>();
        String sql = "SELECT * FROM schedules ORDER BY date DESC, time ASC";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "获取所有日程失败", e);
            }
        }
        
        return schedules;
    }
    
    public boolean addSchedule(ScheduleItem schedule) {
        if (schedule == null || schedule.getTitle() == null || schedule.getTitle().trim().isEmpty()) {
            LOGGER.warning("添加日程失败：标题为空");
            return false;
        }
        
        String sql = "INSERT INTO schedules (title, description, date, time, completed) VALUES (?, ?, ?, ?, ?)";
        
        synchronized (connectionLock) {
            ensureConnection();
            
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
                LOGGER.info("添加日程成功: " + schedule.getTitle());
                return true;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "添加日程失败", e);
                return false;
            }
        }
    }
    
    public boolean updateSchedule(ScheduleItem schedule) {
        if (schedule == null) {
            LOGGER.warning("更新日程失败：对象为空");
            return false;
        }
        
        String sql = "UPDATE schedules SET title = ?, description = ?, date = ?, time = ?, completed = ? WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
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
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    LOGGER.info("更新日程成功，ID: " + schedule.getId());
                    return true;
                }
                return false;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "更新日程失败，ID: " + schedule.getId(), e);
                return false;
            }
        }
    }
    
    public boolean deleteSchedule(int id) {
        String sql = "DELETE FROM schedules WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    LOGGER.info("删除日程成功，ID: " + id);
                    return true;
                }
                return false;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "删除日程失败，ID: " + id, e);
                return false;
            }
        }
    }
    
    public List<FavoritePhrase> getAllPhrases() {
        List<FavoritePhrase> phrases = new ArrayList<>();
        String sql = "SELECT * FROM phrases ORDER BY create_time ASC";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    phrases.add(mapResultSetToPhrase(rs));
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "获取所有常用文案失败", e);
            }
        }
        
        return phrases;
    }
    
    public FavoritePhrase getPhraseById(int id) {
        String sql = "SELECT * FROM phrases WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToPhrase(rs);
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "按ID获取常用文案失败，ID: " + id, e);
            }
        }
        
        return null;
    }
    
    private FavoritePhrase mapResultSetToPhrase(ResultSet rs) throws SQLException {
        FavoritePhrase phrase = new FavoritePhrase();
        phrase.setId(rs.getInt("id"));
        phrase.setContent(rs.getString("content"));
        phrase.setCategory(rs.getString("category"));
        
        String createTimeStr = rs.getString("create_time");
        if (createTimeStr != null && !createTimeStr.isEmpty()) {
            try {
                phrase.setCreateTime(LocalDateTime.parse(createTimeStr, dateTimeFormatter));
            } catch (Exception e) {
                phrase.setCreateTime(LocalDateTime.now());
            }
        }
        
        return phrase;
    }
    
    public List<FavoritePhrase> getPhrasesByCategory(String category) {
        List<FavoritePhrase> phrases = new ArrayList<>();
        String sql = "SELECT * FROM phrases WHERE category = ? ORDER BY create_time ASC";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, category);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        phrases.add(mapResultSetToPhrase(rs));
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "按分类获取常用文案失败，分类: " + category, e);
            }
        }
        
        return phrases;
    }
    
    public boolean addPhrase(FavoritePhrase phrase) {
        if (phrase == null || phrase.getContent() == null || phrase.getContent().trim().isEmpty()) {
            LOGGER.warning("添加常用文案失败：内容为空");
            return false;
        }
        
        String sql = "INSERT INTO phrases (content, category, create_time) VALUES (?, ?, ?)";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, phrase.getContent());
                pstmt.setString(2, phrase.getCategory());
                pstmt.setString(3, phrase.getCreateTime().format(dateTimeFormatter));
                
                pstmt.executeUpdate();
                LOGGER.info("添加常用文案成功");
                return true;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "添加常用文案失败", e);
                return false;
            }
        }
    }
    
    public boolean deletePhrase(int id) {
        String sql = "DELETE FROM phrases WHERE id = ?";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    LOGGER.info("删除常用文案成功，ID: " + id);
                    return true;
                }
                return false;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "删除常用文案失败，ID: " + id, e);
                return false;
            }
        }
    }
    
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM phrases ORDER BY category";
        
        synchronized (connectionLock) {
            ensureConnection();
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    categories.add(rs.getString("category"));
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "获取所有分类失败", e);
            }
        }
        
        return categories;
    }
}
