package com.miniflow.gui.module;

import com.miniflow.core.TextProcessor;
import com.miniflow.model.FavoritePhrase;
import com.miniflow.storage.DatabaseManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import java.util.Map;

public class TextProcessorPanel extends JPanel {
    
    private JTextArea inputArea;
    private JTextArea outputArea;
    private JLabel statsLabel;
    private JTable phrasesTable;
    private DefaultTableModel phrasesTableModel;
    
    public TextProcessorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setResizeWeight(0.75);
        
        JPanel textPanel = createTextProcessingPanel();
        mainSplitPane.setLeftComponent(textPanel);
        
        JPanel phrasesPanel = createPhrasesPanel();
        mainSplitPane.setRightComponent(phrasesPanel);
        
        add(mainSplitPane, BorderLayout.CENTER);
    }
    
    private JPanel createTextProcessingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JLabel titleLabel = new JLabel("文本处理工具");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 10));
        
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel inputLabel = new JLabel("输入文本：");
        inputArea = new JTextArea();
        inputArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setPreferredSize(new Dimension(400, 200));
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputPanel.add(inputScroll, BorderLayout.CENTER);
        
        JPanel outputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel outputLabel = new JLabel("处理结果：");
        outputArea = new JTextArea();
        outputArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(false);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setPreferredSize(new Dimension(400, 200));
        outputPanel.add(outputLabel, BorderLayout.NORTH);
        outputPanel.add(outputScroll, BorderLayout.CENTER);
        
        centerPanel.add(inputPanel);
        centerPanel.add(outputPanel);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        
        JButton deduplicateBtn = createToolButton("去重");
        JButton formatBtn = createToolButton("格式规整");
        JButton clearSpacesBtn = createToolButton("清理空格");
        JButton countBtn = createToolButton("字数统计");
        
        buttonsPanel.add(deduplicateBtn);
        buttonsPanel.add(formatBtn);
        buttonsPanel.add(clearSpacesBtn);
        buttonsPanel.add(countBtn);
        
        JPanel caseButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton upperCaseBtn = createToolButton("转大写");
        JButton lowerCaseBtn = createToolButton("转小写");
        JButton titleCaseBtn = createToolButton("标题格式");
        JButton reverseBtn = createToolButton("反转文本");
        
        caseButtonsPanel.add(upperCaseBtn);
        caseButtonsPanel.add(lowerCaseBtn);
        caseButtonsPanel.add(titleCaseBtn);
        caseButtonsPanel.add(reverseBtn);
        
        JPanel copyPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton copyResultBtn = new JButton("复制结果");
        copyResultBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        copyPanel.add(copyResultBtn);
        
        JPanel allButtonsPanel = new JPanel(new BorderLayout(5, 5));
        JPanel topButtons = new JPanel(new GridLayout(2, 1, 5, 5));
        topButtons.add(buttonsPanel);
        topButtons.add(caseButtonsPanel);
        allButtonsPanel.add(topButtons, BorderLayout.CENTER);
        allButtonsPanel.add(copyPanel, BorderLayout.EAST);
        
        statsLabel = new JLabel(" ");
        statsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(100, 100, 100));
        
        bottomPanel.add(allButtonsPanel, BorderLayout.NORTH);
        bottomPanel.add(statsLabel, BorderLayout.SOUTH);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        deduplicateBtn.addActionListener(e -> processText("deduplicate"));
        formatBtn.addActionListener(e -> processText("format"));
        clearSpacesBtn.addActionListener(e -> processText("clearSpaces"));
        countBtn.addActionListener(e -> showStats());
        upperCaseBtn.addActionListener(e -> processText("upperCase"));
        lowerCaseBtn.addActionListener(e -> processText("lowerCase"));
        titleCaseBtn.addActionListener(e -> processText("titleCase"));
        reverseBtn.addActionListener(e -> processText("reverse"));
        copyResultBtn.addActionListener(e -> copyToClipboard(outputArea.getText()));
        
        return panel;
    }
    
    private JPanel createPhrasesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JLabel titleLabel = new JLabel("常用文案");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "文案内容"};
        phrasesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        phrasesTable = new JTable(phrasesTableModel);
        phrasesTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        phrasesTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        phrasesTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        phrasesTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(phrasesTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        
        JButton copyBtn = new JButton("一键复制");
        JButton addBtn = new JButton("添加");
        JButton deleteBtn = new JButton("删除");
        
        copyBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        addBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(copyBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        loadPhrases();
        
        copyBtn.addActionListener(e -> copySelectedPhrase());
        addBtn.addActionListener(e -> addNewPhrase());
        deleteBtn.addActionListener(e -> deleteSelectedPhrase());
        phrasesTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    copySelectedPhrase();
                }
            }
        });
        
        return panel;
    }
    
    private JButton createToolButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(90, 30));
        return button;
    }
    
    private void processText(String operation) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先输入文本！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String result = "";
        switch (operation) {
            case "deduplicate":
                result = TextProcessor.removeDuplicateLines(input);
                break;
            case "format":
                result = TextProcessor.normalizeFormat(input);
                break;
            case "clearSpaces":
                result = TextProcessor.clearExtraSpaces(input);
                break;
            case "upperCase":
                result = TextProcessor.toUpperCase(input);
                break;
            case "lowerCase":
                result = TextProcessor.toLowerCase(input);
                break;
            case "titleCase":
                result = TextProcessor.toTitleCase(input);
                break;
            case "reverse":
                result = TextProcessor.reverseText(input);
                break;
        }
        
        outputArea.setText(result);
    }
    
    private void showStats() {
        String input = inputArea.getText();
        Map<String, Integer> stats = TextProcessor.countCharacters(input);
        
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("  |  ");
        }
        
        if (sb.length() > 3) {
            sb.setLength(sb.length() - 3);
        }
        
        statsLabel.setText(sb.toString());
    }
    
    private void copyToClipboard(String text) {
        if (text == null || text.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有可复制的内容！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringSelection selection = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, null);
        
        JOptionPane.showMessageDialog(this, "已复制到剪贴板！", "提示", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void loadPhrases() {
        phrasesTableModel.setRowCount(0);
        List<FavoritePhrase> phrases = DatabaseManager.getInstance().getAllPhrases();
        
        for (FavoritePhrase phrase : phrases) {
            String displayContent = phrase.getContent();
            if (displayContent.length() > 30) {
                displayContent = displayContent.substring(0, 30) + "...";
            }
            phrasesTableModel.addRow(new Object[]{phrase.getId(), displayContent});
        }
    }
    
    private void copySelectedPhrase() {
        int selectedRow = phrasesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条文案！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int id = (int) phrasesTableModel.getValueAt(selectedRow, 0);
        List<FavoritePhrase> phrases = DatabaseManager.getInstance().getAllPhrases();
        
        for (FavoritePhrase phrase : phrases) {
            if (phrase.getId() == id) {
                copyToClipboard(phrase.getContent());
                return;
            }
        }
    }
    
    private void addNewPhrase() {
        String content = JOptionPane.showInputDialog(this, "请输入要收藏的文案：", "添加收藏", JOptionPane.PLAIN_MESSAGE);
        
        if (content != null && !content.trim().isEmpty()) {
            FavoritePhrase phrase = new FavoritePhrase(content.trim());
            boolean success = DatabaseManager.getInstance().addPhrase(phrase);
            
            if (success) {
                loadPhrases();
                JOptionPane.showMessageDialog(this, "添加成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deleteSelectedPhrase() {
        int selectedRow = phrasesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的文案！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除这条文案吗？", "确认删除", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) phrasesTableModel.getValueAt(selectedRow, 0);
            boolean success = DatabaseManager.getInstance().deletePhrase(id);
            
            if (success) {
                loadPhrases();
                JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
