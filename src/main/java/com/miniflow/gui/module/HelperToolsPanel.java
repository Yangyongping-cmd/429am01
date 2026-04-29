package com.miniflow.gui.module;

import com.miniflow.model.ScheduleItem;
import com.miniflow.model.TodoItem;
import com.miniflow.storage.DatabaseManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HelperToolsPanel extends JPanel {
    
    private JTabbedPane tabbedPane;
    
    public HelperToolsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("辅助功能");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        add(titleLabel, BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        
        JPanel timerPanel = createTimerPanel();
        JPanel todoPanel = createTodoPanel();
        JPanel schedulePanel = createSchedulePanel();
        
        tabbedPane.addTab("计时器", timerPanel);
        tabbedPane.addTab("待办备忘录", todoPanel);
        tabbedPane.addTab("日程记录", schedulePanel);
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createTimerPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel timerLabel = new JLabel("00:00:00");
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 60));
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerPanel.add(timerLabel, gbc);
        
        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JRadioButton countDownRadio = new JRadioButton("倒计时");
        JRadioButton stopwatchRadio = new JRadioButton("秒表", true);
        countDownRadio.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        stopwatchRadio.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(countDownRadio);
        modeGroup.add(stopwatchRadio);
        
        modePanel.add(countDownRadio);
        modePanel.add(stopwatchRadio);
        centerPanel.add(modePanel, gbc);
        
        JPanel countdownPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        countdownPanel.setVisible(false);
        
        JSpinner hourSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 23, 1));
        JSpinner minuteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        JSpinner secondSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        
        hourSpinner.setFont(new Font("Consolas", Font.PLAIN, 16));
        minuteSpinner.setFont(new Font("Consolas", Font.PLAIN, 16));
        secondSpinner.setFont(new Font("Consolas", Font.PLAIN, 16));
        
        hourSpinner.setPreferredSize(new Dimension(60, 30));
        minuteSpinner.setPreferredSize(new Dimension(60, 30));
        secondSpinner.setPreferredSize(new Dimension(60, 30));
        
        JLabel hourLabel = new JLabel("时");
        JLabel minuteLabel = new JLabel("分");
        JLabel secondLabel = new JLabel("秒");
        hourLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        minuteLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        secondLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        countdownPanel.add(hourSpinner);
        countdownPanel.add(hourLabel);
        countdownPanel.add(minuteSpinner);
        countdownPanel.add(minuteLabel);
        countdownPanel.add(secondSpinner);
        countdownPanel.add(secondLabel);
        
        centerPanel.add(countdownPanel, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JButton startBtn = new JButton("开始");
        JButton pauseBtn = new JButton("暂停");
        JButton resetBtn = new JButton("重置");
        
        startBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        pauseBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        resetBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        startBtn.setPreferredSize(new Dimension(90, 35));
        pauseBtn.setPreferredSize(new Dimension(90, 35));
        resetBtn.setPreferredSize(new Dimension(90, 35));
        
        pauseBtn.setEnabled(false);
        
        buttonPanel.add(startBtn);
        buttonPanel.add(pauseBtn);
        buttonPanel.add(resetBtn);
        
        centerPanel.add(buttonPanel, gbc);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        Timer[] timerHolder = new Timer[1];
        final long[] elapsedMillis = {0};
        final long[] targetMillis = {0};
        final boolean[] isRunning = {false};
        final boolean[] isCountdown = {false};
        
        countDownRadio.addActionListener(e -> {
            isCountdown[0] = true;
            countdownPanel.setVisible(true);
            resetTimer(timerLabel, elapsedMillis, isRunning);
            startBtn.setEnabled(true);
            pauseBtn.setEnabled(false);
        });
        
        stopwatchRadio.addActionListener(e -> {
            isCountdown[0] = false;
            countdownPanel.setVisible(false);
            resetTimer(timerLabel, elapsedMillis, isRunning);
            startBtn.setEnabled(true);
            pauseBtn.setEnabled(false);
        });
        
        startBtn.addActionListener(e -> {
            if (isCountdown[0]) {
                int hours = (int) hourSpinner.getValue();
                int minutes = (int) minuteSpinner.getValue();
                int seconds = (int) secondSpinner.getValue();
                
                if (hours == 0 && minutes == 0 && seconds == 0) {
                    JOptionPane.showMessageDialog(this, "请设置倒计时时间！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                
                targetMillis[0] = (hours * 3600L + minutes * 60L + seconds) * 1000L;
                elapsedMillis[0] = targetMillis[0];
                countdownPanel.setEnabled(false);
            } else {
                elapsedMillis[0] = 0;
            }
            
            isRunning[0] = true;
            startBtn.setEnabled(false);
            pauseBtn.setEnabled(true);
            countDownRadio.setEnabled(false);
            stopwatchRadio.setEnabled(false);
            
            final long[] startTime = {System.currentTimeMillis() - (isCountdown[0] ? targetMillis[0] - elapsedMillis[0] : elapsedMillis[0])};
            
            timerHolder[0] = new Timer(100, evt -> {
                if (isCountdown[0]) {
                    elapsedMillis[0] = targetMillis[0] - (System.currentTimeMillis() - startTime[0]);
                    if (elapsedMillis[0] <= 0) {
                        elapsedMillis[0] = 0;
                        isRunning[0] = false;
                        timerHolder[0].stop();
                        startBtn.setEnabled(true);
                        pauseBtn.setEnabled(false);
                        countDownRadio.setEnabled(true);
                        stopwatchRadio.setEnabled(true);
                        countdownPanel.setEnabled(true);
                        Toolkit.getDefaultToolkit().beep();
                        JOptionPane.showMessageDialog(this, "倒计时结束！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    elapsedMillis[0] = System.currentTimeMillis() - startTime[0];
                }
                updateTimerDisplay(timerLabel, elapsedMillis[0]);
            });
            
            timerHolder[0].start();
        });
        
        pauseBtn.addActionListener(e -> {
            if (isRunning[0] && timerHolder[0] != null) {
                isRunning[0] = false;
                timerHolder[0].stop();
                startBtn.setEnabled(true);
                pauseBtn.setEnabled(false);
                startBtn.setText("继续");
            }
        });
        
        resetBtn.addActionListener(e -> {
            if (timerHolder[0] != null && timerHolder[0].isRunning()) {
                timerHolder[0].stop();
            }
            resetTimer(timerLabel, elapsedMillis, isRunning);
            startBtn.setEnabled(true);
            startBtn.setText("开始");
            pauseBtn.setEnabled(false);
            countDownRadio.setEnabled(true);
            stopwatchRadio.setEnabled(true);
            countdownPanel.setEnabled(true);
        });
        
        return panel;
    }
    
    private void updateTimerDisplay(JLabel label, long millis) {
        long hours = millis / 3600000;
        long minutes = (millis % 3600000) / 60000;
        long seconds = (millis % 60000) / 1000;
        
        label.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }
    
    private void resetTimer(JLabel label, long[] elapsedMillis, boolean[] isRunning) {
        elapsedMillis[0] = 0;
        isRunning[0] = false;
        label.setText("00:00:00");
    }
    
    private JPanel createTodoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        final List<TodoItem> currentTodoList = new ArrayList<>();
        
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JTextField todoInput = new JTextField();
        todoInput.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        todoInput.setPreferredSize(new Dimension(300, 30));
        
        JButton addBtn = new JButton("添加");
        addBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"高优先级", "中优先级", "低优先级"});
        priorityCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        priorityCombo.setSelectedIndex(1);
        
        addPanel.add(new JLabel("待办事项："));
        addPanel.add(todoInput);
        addPanel.add(priorityCombo);
        addPanel.add(addBtn);
        
        topPanel.add(addPanel, BorderLayout.CENTER);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"完成", "优先级", "内容", "创建时间", "ID"};
        DefaultTableModel todoTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class;
                }
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        
        JTable todoTable = new JTable(todoTableModel);
        todoTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        todoTable.setRowHeight(30);
        todoTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        todoTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        todoTable.getColumnModel().getColumn(2).setPreferredWidth(400);
        todoTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        todoTable.getColumnModel().getColumn(4).setMinWidth(0);
        todoTable.getColumnModel().getColumn(4).setMaxWidth(0);
        todoTable.getColumnModel().getColumn(4).setWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(todoTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton deleteBtn = new JButton("删除选中");
        JButton clearCompletedBtn = new JButton("清除已完成");
        JButton refreshBtn = new JButton("刷新");
        
        deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        clearCompletedBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        refreshBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        bottomPanel.add(refreshBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(clearCompletedBtn);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        final Runnable loadTodos = new Runnable() {
            @Override
            public void run() {
                currentTodoList.clear();
                todoTableModel.setRowCount(0);
                List<TodoItem> todos = DatabaseManager.getInstance().getAllTodos();
                currentTodoList.addAll(todos);
                
                for (TodoItem todo : todos) {
                    todoTableModel.addRow(new Object[]{
                        todo.isCompleted(),
                        todo.getPriorityText(),
                        todo.getContent(),
                        todo.getCreateTime().format(formatter),
                        todo.getId()
                    });
                }
            }
        };
        
        loadTodos.run();
        
        addBtn.addActionListener(e -> {
            String content = todoInput.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入待办事项内容！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            TodoItem todo = new TodoItem(content);
            int priorityIndex = priorityCombo.getSelectedIndex();
            todo.setPriority(3 - priorityIndex);
            
            boolean success = DatabaseManager.getInstance().addTodo(todo);
            if (success) {
                todoInput.setText("");
                loadTodos.run();
                JOptionPane.showMessageDialog(this, "添加成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        todoTable.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 0) {
                int row = e.getFirstRow();
                if (row < 0 || row >= todoTableModel.getRowCount()) {
                    return;
                }
                
                boolean completed = (Boolean) todoTableModel.getValueAt(row, 0);
                int todoId = (Integer) todoTableModel.getValueAt(row, 4);
                
                TodoItem todo = DatabaseManager.getInstance().getTodoById(todoId);
                if (todo != null) {
                    todo.setCompleted(completed);
                    DatabaseManager.getInstance().updateTodo(todo);
                }
            }
        });
        
        deleteBtn.addActionListener(e -> {
            int selectedRow = todoTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择要删除的项！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "确定要删除吗？", "确认", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                int todoId = (Integer) todoTableModel.getValueAt(selectedRow, 4);
                boolean success = DatabaseManager.getInstance().deleteTodo(todoId);
                
                if (success) {
                    loadTodos.run();
                    JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        clearCompletedBtn.addActionListener(e -> {
            List<TodoItem> todos = DatabaseManager.getInstance().getAllTodos();
            int deletedCount = 0;
            
            for (TodoItem todo : todos) {
                if (todo.isCompleted()) {
                    DatabaseManager.getInstance().deleteTodo(todo.getId());
                    deletedCount++;
                }
            }
            
            if (deletedCount > 0) {
                loadTodos.run();
                JOptionPane.showMessageDialog(this, "已清除 " + deletedCount + " 个已完成的待办事项", "提示", 
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "没有已完成的待办事项", "提示", 
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        refreshBtn.addActionListener(e -> loadTodos.run());
        
        return panel;
    }
    
    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        final List<ScheduleItem> currentScheduleList = new ArrayList<>();
        
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JLabel dateLabel = new JLabel("选择日期：");
        dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JTextField dateField = new JTextField();
        dateField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        dateField.setEditable(false);
        dateField.setPreferredSize(new Dimension(120, 30));
        
        LocalDate today = LocalDate.now();
        final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        dateField.setText(today.format(dateFormatter));
        
        JButton prevDayBtn = new JButton("前一天");
        JButton nextDayBtn = new JButton("后一天");
        JButton todayBtn = new JButton("今天");
        
        prevDayBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        nextDayBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        todayBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        datePanel.add(dateLabel);
        datePanel.add(prevDayBtn);
        datePanel.add(dateField);
        datePanel.add(nextDayBtn);
        datePanel.add(todayBtn);
        
        topPanel.add(datePanel, BorderLayout.WEST);
        
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton addScheduleBtn = new JButton("添加日程");
        addScheduleBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        addPanel.add(addScheduleBtn);
        
        topPanel.add(addPanel, BorderLayout.EAST);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        String[] columns = {"时间", "标题", "描述", "完成", "ID"};
        DefaultTableModel scheduleTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) {
                    return Boolean.class;
                }
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };
        
        JTable scheduleTable = new JTable(scheduleTableModel);
        scheduleTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        scheduleTable.setRowHeight(30);
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(350);
        scheduleTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        scheduleTable.getColumnModel().getColumn(4).setMinWidth(0);
        scheduleTable.getColumnModel().getColumn(4).setMaxWidth(0);
        scheduleTable.getColumnModel().getColumn(4).setWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton deleteScheduleBtn = new JButton("删除选中");
        deleteScheduleBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        bottomPanel.add(deleteScheduleBtn);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        final LocalDate[] currentDate = {today};
        final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        final Runnable loadSchedules = new Runnable() {
            @Override
            public void run() {
                currentScheduleList.clear();
                scheduleTableModel.setRowCount(0);
                List<ScheduleItem> schedules = DatabaseManager.getInstance().getSchedulesByDate(currentDate[0]);
                currentScheduleList.addAll(schedules);
                
                for (ScheduleItem schedule : schedules) {
                    String timeStr = schedule.getTime() != null ? schedule.getTime().format(timeFormatter) : "全天";
                    scheduleTableModel.addRow(new Object[]{
                        timeStr,
                        schedule.getTitle(),
                        schedule.getDescription() != null ? schedule.getDescription() : "",
                        schedule.isCompleted(),
                        schedule.getId()
                    });
                }
            }
        };
        
        loadSchedules.run();
        
        prevDayBtn.addActionListener(e -> {
            currentDate[0] = currentDate[0].minusDays(1);
            dateField.setText(currentDate[0].format(dateFormatter));
            loadSchedules.run();
        });
        
        nextDayBtn.addActionListener(e -> {
            currentDate[0] = currentDate[0].plusDays(1);
            dateField.setText(currentDate[0].format(dateFormatter));
            loadSchedules.run();
        });
        
        todayBtn.addActionListener(e -> {
            currentDate[0] = LocalDate.now();
            dateField.setText(currentDate[0].format(dateFormatter));
            loadSchedules.run();
        });
        
        addScheduleBtn.addActionListener(e -> {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加日程", true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(this);
            
            JPanel dialogPanel = new JPanel(new GridBagLayout());
            dialogPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            gbc.gridx = 0;
            gbc.gridy = 0;
            dialogPanel.add(new JLabel("标题："), gbc);
            
            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            JTextField titleField = new JTextField();
            titleField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            dialogPanel.add(titleField, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            dialogPanel.add(new JLabel("时间："), gbc);
            
            gbc.gridx = 1;
            gbc.gridy = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            JSpinner hourSpinner = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
            JSpinner minuteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
            JCheckBox allDayCheck = new JCheckBox("全天");
            
            hourSpinner.setFont(new Font("Consolas", Font.PLAIN, 14));
            minuteSpinner.setFont(new Font("Consolas", Font.PLAIN, 14));
            allDayCheck.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            
            timePanel.add(hourSpinner);
            timePanel.add(new JLabel(":"));
            timePanel.add(minuteSpinner);
            timePanel.add(allDayCheck);
            dialogPanel.add(timePanel, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            dialogPanel.add(new JLabel("描述："), gbc);
            
            gbc.gridx = 1;
            gbc.gridy = 2;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            JTextArea descArea = new JTextArea();
            descArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setPreferredSize(new Dimension(250, 100));
            dialogPanel.add(descScroll, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            gbc.weighty = 0;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            
            JButton okBtn = new JButton("确定");
            JButton cancelBtn = new JButton("取消");
            
            okBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            
            buttonPanel.add(okBtn);
            buttonPanel.add(cancelBtn);
            dialogPanel.add(buttonPanel, gbc);
            
            allDayCheck.addActionListener(e1 -> {
                hourSpinner.setEnabled(!allDayCheck.isSelected());
                minuteSpinner.setEnabled(!allDayCheck.isSelected());
            });
            
            okBtn.addActionListener(e1 -> {
                String title = titleField.getText().trim();
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入日程标题！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                
                ScheduleItem schedule = new ScheduleItem();
                schedule.setTitle(title);
                schedule.setDate(currentDate[0]);
                schedule.setDescription(descArea.getText().trim());
                
                if (!allDayCheck.isSelected()) {
                    int hour = (int) hourSpinner.getValue();
                    int minute = (int) minuteSpinner.getValue();
                    schedule.setTime(LocalTime.of(hour, minute));
                }
                
                boolean success = DatabaseManager.getInstance().addSchedule(schedule);
                if (success) {
                    dialog.dispose();
                    loadSchedules.run();
                    JOptionPane.showMessageDialog(this, "添加成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelBtn.addActionListener(e1 -> dialog.dispose());
            
            dialog.add(dialogPanel);
            dialog.setVisible(true);
        });
        
        scheduleTable.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 3) {
                int row = e.getFirstRow();
                if (row < 0 || row >= scheduleTableModel.getRowCount()) {
                    return;
                }
                
                boolean completed = (Boolean) scheduleTableModel.getValueAt(row, 3);
                int scheduleId = (Integer) scheduleTableModel.getValueAt(row, 4);
                
                ScheduleItem schedule = DatabaseManager.getInstance().getScheduleById(scheduleId);
                if (schedule != null) {
                    schedule.setCompleted(completed);
                    DatabaseManager.getInstance().updateSchedule(schedule);
                }
            }
        });
        
        deleteScheduleBtn.addActionListener(e -> {
            int selectedRow = scheduleTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择要删除的日程！", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "确定要删除这个日程吗？", "确认", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                int scheduleId = (Integer) scheduleTableModel.getValueAt(selectedRow, 4);
                boolean success = DatabaseManager.getInstance().deleteSchedule(scheduleId);
                
                if (success) {
                    loadSchedules.run();
                    JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        return panel;
    }
}
