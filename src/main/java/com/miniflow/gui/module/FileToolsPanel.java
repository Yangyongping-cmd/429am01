package com.miniflow.gui.module;

import com.miniflow.core.FileTools;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileToolsPanel extends JPanel {
    
    private JTextField directoryField;
    private JTextField searchField;
    private JTextField extensionField;
    private JTable filesTable;
    private DefaultTableModel filesTableModel;
    private List<File> currentFiles;
    
    private JTabbedPane tabbedPane;
    
    public FileToolsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("数据工具");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        add(titleLabel, BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        
        JPanel searchPanel = createSearchPanel();
        JPanel renamePanel = createRenamePanel();
        
        tabbedPane.addTab("文件检索", searchPanel);
        tabbedPane.addTab("批量重命名", renamePanel);
        
        add(tabbedPane, BorderLayout.CENTER);
        
        currentFiles = new ArrayList<>();
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel searchOptionsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        searchOptionsPanel.add(new JLabel("目录："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        directoryField = new JTextField();
        directoryField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        directoryField.setPreferredSize(new Dimension(300, 25));
        searchOptionsPanel.add(directoryField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton browseBtn = new JButton("浏览");
        browseBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchOptionsPanel.add(browseBtn, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        searchOptionsPanel.add(new JLabel("关键词："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        searchField = new JTextField();
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchOptionsPanel.add(searchField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        searchOptionsPanel.add(new JLabel("扩展名："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        extensionField = new JTextField();
        extensionField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        extensionField.setToolTipText("例如：.txt, .pdf, .docx");
        searchOptionsPanel.add(extensionField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton searchBtn = new JButton("搜索");
        searchBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchOptionsPanel.add(searchBtn, gbc);
        
        panel.add(searchOptionsPanel, BorderLayout.NORTH);
        
        String[] columns = {"文件名", "大小", "路径", "扩展名"};
        filesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        filesTable = new JTable(filesTableModel);
        filesTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filesTable.setRowHeight(25);
        filesTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        filesTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        filesTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        filesTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        
        JScrollPane scrollPane = new JScrollPane(filesTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton openFolderBtn = new JButton("打开所在文件夹");
        openFolderBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buttonPanel.add(openFolderBtn);
        
        JButton addToRenameBtn = new JButton("添加到重命名列表");
        addToRenameBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buttonPanel.add(addToRenameBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        browseBtn.addActionListener(e -> browseDirectory());
        searchBtn.addActionListener(e -> searchFiles());
        openFolderBtn.addActionListener(e -> openSelectedFolder());
        addToRenameBtn.addActionListener(e -> addToRenameList());
        
        return panel;
    }
    
    private JPanel createRenamePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel optionsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        optionsPanel.add(new JLabel("命名方式："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        JComboBox<String> renameModeCombo = new JComboBox<>(new String[]{
            "添加前缀/后缀", "查找替换", "序列编号"
        });
        renameModeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        renameModeCombo.setPreferredSize(new Dimension(150, 25));
        optionsPanel.add(renameModeCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        optionsPanel.add(new JLabel("前缀："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField prefixField = new JTextField();
        prefixField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        optionsPanel.add(prefixField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        optionsPanel.add(new JLabel("后缀："), gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField suffixField = new JTextField();
        suffixField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        optionsPanel.add(suffixField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        optionsPanel.add(new JLabel("查找："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField searchReplaceField = new JTextField();
        searchReplaceField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        optionsPanel.add(searchReplaceField, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        optionsPanel.add(new JLabel("替换为："), gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField replaceWithField = new JTextField();
        replaceWithField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        optionsPanel.add(replaceWithField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        optionsPanel.add(new JLabel("起始编号："), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JSpinner startIndexSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        startIndexSpinner.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        optionsPanel.add(startIndexSpinner, gbc);
        
        gbc.gridx = 4;
        gbc.gridy = 3;
        gbc.gridheight = 2;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        
        JButton addFilesBtn = new JButton("添加文件");
        addFilesBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buttonsPanel.add(addFilesBtn);
        
        JButton executeRenameBtn = new JButton("执行重命名");
        executeRenameBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buttonsPanel.add(executeRenameBtn);
        
        optionsPanel.add(buttonsPanel, gbc);
        
        panel.add(optionsPanel, BorderLayout.NORTH);
        
        String[] renameColumns = {"原文件名", "新文件名", "大小", "路径"};
        DefaultTableModel renameTableModel = new DefaultTableModel(renameColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };
        
        JTable renameTable = new JTable(renameTableModel);
        renameTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        renameTable.setRowHeight(25);
        renameTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        renameTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        renameTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        renameTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        
        JScrollPane renameScrollPane = new JScrollPane(renameTable);
        panel.add(renameScrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton removeBtn = new JButton("移除选中");
        removeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        bottomPanel.add(removeBtn);
        
        JButton clearBtn = new JButton("清空列表");
        clearBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        bottomPanel.add(clearBtn);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void browseDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("选择目录");
        
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = chooser.getSelectedFile();
            directoryField.setText(selectedDir.getAbsolutePath());
        }
    }
    
    private void searchFiles() {
        String directory = directoryField.getText().trim();
        if (directory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选择目录！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        File dir = new File(directory);
        if (!dir.exists() || !dir.isDirectory()) {
            JOptionPane.showMessageDialog(this, "目录不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String keyword = searchField.getText().trim();
        String extension = extensionField.getText().trim();
        
        try {
            currentFiles = FileTools.searchFiles(directory, keyword, extension);
            
            filesTableModel.setRowCount(0);
            for (File file : currentFiles) {
                filesTableModel.addRow(new Object[]{
                    file.getName(),
                    FileTools.formatFileSize(file.length()),
                    file.getParent(),
                    FileTools.getFileExtension(file)
                });
            }
            
            JOptionPane.showMessageDialog(this, "找到 " + currentFiles.size() + " 个文件", "搜索完成", 
                    JOptionPane.INFORMATION_MESSAGE);
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "搜索出错：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openSelectedFolder() {
        int selectedRow = filesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个文件！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String path = (String) filesTableModel.getValueAt(selectedRow, 2);
        try {
            Desktop.getDesktop().open(new File(path));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "无法打开文件夹：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addToRenameList() {
        int[] selectedRows = filesTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要添加的文件！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        tabbedPane.setSelectedIndex(1);
        JOptionPane.showMessageDialog(this, "已添加 " + selectedRows.length + " 个文件到重命名列表", "提示", 
                JOptionPane.INFORMATION_MESSAGE);
    }
}
