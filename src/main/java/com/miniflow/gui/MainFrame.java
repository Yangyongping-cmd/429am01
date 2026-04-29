package com.miniflow.gui;

import com.miniflow.gui.module.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private static final String APP_TITLE = "MiniFlow 轻量快捷工具箱";
    private static final int WIDTH = 900;
    private static final int HEIGHT = 650;
    
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    public MainFrame() {
        initFrame();
        initComponents();
    }
    
    private void initFrame() {
        setTitle(APP_TITLE);
        setSize(WIDTH, HEIGHT);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        contentPanel.add(new TextProcessorPanel(), "text");
        contentPanel.add(new FileToolsPanel(), "file");
        contentPanel.add(new HelperToolsPanel(), "helper");
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(240, 240, 245));
        sidebar.setPreferredSize(new Dimension(180, HEIGHT));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        JLabel titleLabel = new JLabel("MiniFlow");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        sidebar.add(titleLabel);
        
        JToggleButton textBtn = createSidebarButton("文本处理", "text");
        JToggleButton fileBtn = createSidebarButton("数据工具", "file");
        JToggleButton helperBtn = createSidebarButton("辅助功能", "helper");
        
        ButtonGroup group = new ButtonGroup();
        group.add(textBtn);
        group.add(fileBtn);
        group.add(helperBtn);
        
        textBtn.setSelected(true);
        
        sidebar.add(textBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(fileBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(helperBtn);
        sidebar.add(Box.createVerticalGlue());
        
        return sidebar;
    }
    
    private JToggleButton createSidebarButton(String text, String cardName) {
        JToggleButton button = new JToggleButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setMaximumSize(new Dimension(160, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        
        button.addActionListener(e -> cardLayout.show(contentPanel, cardName));
        
        return button;
    }
}
