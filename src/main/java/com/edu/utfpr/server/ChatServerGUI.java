package com.edu.utfpr.server;

// ========================================
// INTERFACE GRÁFICA DO SERVIDOR
// ========================================
// Esta GUI moderna é um diferencial do projeto.
// Oferece 4 abas de monitoramento em tempo real:
// 1. Dashboard: Estatísticas gerais (usuários, grupos, mensagens)
// 2. Usuários Online: Tabela com todos os usuários conectados
// 3. Grupos Ativos: Tabela com grupos e número de membros
// 4. Logs: Histórico de eventos (registros, logins, criação de grupos)
// 
// Auto-refresh: Atualiza dados automaticamente a cada 5 segundos
// ========================================

import com.edu.utfpr.core.entities.Chat;
import com.edu.utfpr.core.entities.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.rmi.RemoteException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

/**
 * Interface gráfica do servidor WhatsUT.
 * Dashboard moderno com monitoramento em tempo real de usuários, grupos e eventos.
 */
public class ChatServerGUI extends JFrame {
    private final ChatServer server;
    private final ServerConfig config;
    
    private JTextArea logArea;
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JTable groupsTable;
    private DefaultTableModel groupsTableModel;
    private JLabel statusLabel;
    private JLabel usersCountLabel;
    private JLabel groupsCountLabel;
    private JLabel messagesCountLabel;
    
    private Timer refreshTimer;
    private int totalMessages = 0;
    
    public ChatServerGUI(ChatServer server, ServerConfig config) {
        this.server = server;
        this.config = config;
        
        initComponents();
        startAutoRefresh();
    }
    
    private void initComponents() {
        setTitle("WhatsUT - Painel do Servidor");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Painel principal com abas
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Aba Dashboard
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        
        // Aba Usuários
        tabbedPane.addTab("Usuários Online", createUsersPanel());
        
        // Aba Grupos
        tabbedPane.addTab("Grupos Ativos", createGroupsPanel());
        
        // Aba Logs
        tabbedPane.addTab("Logs", createLogsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Barra de status
        add(createStatusBar(), BorderLayout.SOUTH);
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel titleLabel = new JLabel("Dashboard do Servidor WhatsUT", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Estatísticas
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        
        // Cards de estatísticas
        usersCountLabel = createStatCard("Usuários Online", "0", new Color(52, 152, 219));
        groupsCountLabel = createStatCard("Grupos Ativos", "0", new Color(46, 204, 113));
        messagesCountLabel = createStatCard("Mensagens Total", "0", new Color(155, 89, 182));
        
        JLabel hostLabel = createStatCard("Host", config.getHost(), new Color(241, 196, 15));
        JLabel portLabel = createStatCard("Porta RMI", String.valueOf(config.getPort()), new Color(230, 126, 34));
        JLabel serviceLabel = createStatCard("Serviço", config.getServiceName(), new Color(231, 76, 60));
        
        statsPanel.add(usersCountLabel);
        statsPanel.add(groupsCountLabel);
        statsPanel.add(messagesCountLabel);
        statsPanel.add(hostLabel);
        statsPanel.add(portLabel);
        statsPanel.add(serviceLabel);
        
        panel.add(statsPanel, BorderLayout.CENTER);
        
        // Informações do servidor
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informações do Servidor"));
        infoPanel.add(new JLabel("  Tamanho máximo de arquivo: " + (config.getMaxFileSize() / 1024 / 1024) + " MB"));
        infoPanel.add(new JLabel("  Máximo de membros por grupo: " + config.getMaxGroupMembers()));
        infoPanel.add(new JLabel("  Timeout de sessão: " + (config.getSessionTimeout() / 1000 / 60) + " minutos"));
        infoPanel.add(new JLabel("  Status: Servidor Online"));
        
        panel.add(infoPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JLabel createStatCard(String title, String value, Color color) {
        JLabel card = new JLabel("<html><div style='text-align: center; padding: 20px;'>" +
                "<h2 style='margin: 0; color: white;'>" + value + "</h2>" +
                "<p style='margin: 5px 0 0 0; color: white;'>" + title + "</p>" +
                "</div></html>");
        card.setOpaque(true);
        card.setBackground(color);
        card.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        return card;
    }
    
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Tabela de usuários
        String[] columnNames = {"Nome de Usuário", "Status", "Chats Ativos"};
        usersTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(usersTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Botão de atualizar
        JButton refreshButton = new JButton("Atualizar Lista");
        refreshButton.addActionListener(e -> updateUsersTable());
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createGroupsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Tabela de grupos
        String[] columnNames = {"Nome do Grupo", "Admin", "Membros", "Tipo", "Mensagens"};
        groupsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        groupsTable = new JTable(groupsTableModel);
        groupsTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(groupsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Botão de atualizar
        JButton refreshButton = new JButton("Atualizar Lista");
        refreshButton.addActionListener(e -> updateGroupsTable());
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearButton = new JButton("Limpar Logs");
        clearButton.addActionListener(e -> logArea.setText(""));
        buttonPanel.add(clearButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        addLog("Servidor iniciado com sucesso");
        
        return panel;
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        
        statusLabel = new JLabel("  Servidor Online - WhatsUT RMI Server");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel timeLabel = new JLabel(new SimpleDateFormat("HH:mm:ss").format(new Date()) + "  ");
        Timer timeTimer = new Timer(1000, e -> 
            timeLabel.setText(new SimpleDateFormat("HH:mm:ss").format(new Date()) + "  "));
        timeTimer.start();
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private void startAutoRefresh() {
        refreshTimer = new Timer(5000, e -> {
            updateUsersTable();
            updateGroupsTable();
            updateStatistics();
        });
        refreshTimer.start();
    }
    
    private void updateUsersTable() {
        try {
            usersTableModel.setRowCount(0);
            List<User> users = server.getCurrentUsers();
            
            for (User user : users) {
                int chatCount = server.getMyChats(user.getName()).size();
                usersTableModel.addRow(new Object[]{
                    user.getName(),
                    "Online",
                    chatCount
                });
            }
        } catch (RemoteException e) {
            addLog("Erro ao atualizar lista de usuários: " + e.getMessage());
        }
    }
    
    private void updateGroupsTable() {
        try {
            groupsTableModel.setRowCount(0);
            List<Chat> groups = server.getAllGroups();
            
            for (Chat group : groups) {
                groupsTableModel.addRow(new Object[]{
                    group.getName(),
                    group.getAdmin().getName(),
                    group.getMembers().size(),
                    group.getIsGroup() ? "Público" : "Privado",
                    group.getMessages().size()
                });
                totalMessages += group.getMessages().size();
            }
        } catch (RemoteException e) {
            addLog("Erro ao atualizar lista de grupos: " + e.getMessage());
        }
    }
    
    private void updateStatistics() {
        try {
            int usersCount = server.getCurrentUsers().size();
            int groupsCount = server.getAllGroups().size();
            
            updateStatCard(usersCountLabel, String.valueOf(usersCount));
            updateStatCard(groupsCountLabel, String.valueOf(groupsCount));
            updateStatCard(messagesCountLabel, String.valueOf(totalMessages));
        } catch (RemoteException e) {
            addLog("Erro ao atualizar estatísticas: " + e.getMessage());
        }
    }
    
    private void updateStatCard(JLabel card, String value) {
        String currentText = card.getText();
        String title = currentText.substring(currentText.lastIndexOf("<p"), currentText.lastIndexOf("</p>") + 4);
        card.setText("<html><div style='text-align: center; padding: 20px;'>" +
                "<h2 style='margin: 0; color: white;'>" + value + "</h2>" +
                title +
                "</div></html>");
    }
    
    public void addLog(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }
}
