package com.edu.utfpr.server;

// ========================================
// SERVIDOR RMI - NÚCLEO DO SISTEMA
// ========================================
// Este é o componente central da aplicação WhatsUT.
// Responsável por:
// - Gerenciar todos os usuários conectados
// - Criar e administrar grupos públicos e chats privados
// - Distribuir mensagens e arquivos entre clientes
// - Validar autenticação com criptografia BCrypt
// - Notificar clientes através de callbacks RMI
// ========================================

import com.edu.utfpr.client.IChatClient;
import com.edu.utfpr.core.entities.Chat;
import com.edu.utfpr.core.entities.Messages;
import com.edu.utfpr.core.entities.User;
import com.edu.utfpr.core.exceptions.InvalidUserOrPasswordException;
import com.edu.utfpr.core.exceptions.UserAlreadyRegisteredException;
import com.edu.utfpr.core.security.PasswordEncryption;
import com.formdev.flatlaf.FlatLightLaf;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Servidor RMI principal do WhatsUT.
 * Gerencia toda a lógica de negócio: usuários, grupos, mensagens e autenticação.
 */
public class ChatServer extends UnicastRemoteObject implements IChatServer {
    private static final Logger LOGGER = Logger.getLogger(ChatServer.class.getName());
    private static final int RMI_REGISTRY_PORT = 1099; // Porta padrão do RMI
    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_SERVICE_NAME = "GroupChatService";
    
    // Estruturas de dados principais
    private final Vector<User> users;                    // Usuários conectados (thread-safe)
    private final Map<String, String> userCredentials;   // Login -> Senha criptografada (BCrypt)
    private final List<Chat> groups;                     // Grupos públicos
    private final List<Chat> privateGroups;              // Chats privados (1-1)
    private final ServerConfig config;                   // Configurações do servidor
    private static ChatServerGUI serverGUI;              // Interface gráfica do servidor

    /**
     * Construtor do servidor.
     * Inicializa as estruturas de dados e carrega configurações.
     */
    public ChatServer() throws RemoteException {
        super();
        users = new Vector<>(10, 1);
        userCredentials = new HashMap<>();
        groups = new ArrayList<>();
        privateGroups = new ArrayList<>();
        config = new ServerConfig();
    }

    /**
     * Método principal - Inicializa o servidor RMI.
     * IMPORTANTE PARA APRESENTAÇÃO:
     * 1. Aplica tema moderno FlatLaf
     * 2. Cria registro RMI na porta 1099
     * 3. Registra serviço no RMI Registry
     * 4. Inicializa interface gráfica do servidor
     */
    public static void main(String[] args) {
        // 1️⃣ Configura o tema visual moderno (FlatLaf)
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            LOGGER.warning("Não foi possível aplicar o tema FlatLaf");
        }
        
        // 2️⃣ Inicia o RMI Registry na porta 1099
        startRMIRegistry();
        
        try {
            ChatServer server = new ChatServer();
            ServerConfig config = server.config;
            
            // Carrega configurações (host e nome do serviço)
            String hostName = config.getHost();
            String serviceName = config.getServiceName();

            // Permite passar host e nome do serviço via argumentos
            if (args.length == 2) {
                hostName = args[0];
                serviceName = args[1];
            }

            final String finalHostName = hostName;
            final String finalServiceName = serviceName;

            // 3️⃣ Registra o serviço RMI (clientes se conectam a este nome)
            Naming.rebind("rmi://" + hostName + "/" + serviceName, server);
            LOGGER.info("Servidor RMI WhatsUI executando...");
            
            // 4️⃣ Inicializa a GUI moderna do servidor (Dashboard, Usuários, Grupos, Logs)
            SwingUtilities.invokeLater(() -> {
                serverGUI = new ChatServerGUI(server, config);
                serverGUI.setVisible(true);
                serverGUI.addLog("Servidor iniciado em " + finalHostName + ":" + config.getPort());
                serverGUI.addLog("Serviço RMI registrado como: " + finalServiceName);
            });
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro na inicialização do servidor", e);
        }
    }

    /**
     * Cria o RMI Registry na porta 1099.
     * Registry = "catálogo" onde serviços RMI são registrados e clientes os encontram.
     */
    public static void startRMIRegistry() {
        try {
            java.rmi.registry.LocateRegistry.createRegistry(RMI_REGISTRY_PORT);
            LOGGER.info("Servidor RMI online");
        } catch (RemoteException e) {
            LOGGER.log(Level.SEVERE, "Erro ao iniciar registro RMI", e);
        }
    }

    /**
     * MÉTODO RMI: Cria um novo grupo público.
     * IMPORTANTE PARA APRESENTAÇÃO:
     * - Gera GUID único para o grupo
     * - Define o criador como administrador
     * - exitAdminMethodRandom: true = escolhe novo admin ao sair | false = deleta grupo
     * - Notifica todos os clientes sobre o novo grupo
     * - Registra log na GUI do servidor
     */
    @Override
    public void createChatGroup(String chatName, String creatorUsername, boolean exitAdminMethodRandom)
            throws RemoteException {
        // Busca usuário criador
        User creator = users.stream().filter(user -> user.getName().equals(creatorUsername)).findFirst().orElse(null);

        // Gera ID único para o grupo
        UUID guid = UUID.randomUUID();

        // Cria objeto Chat (grupo)
        Chat chat = new Chat(
                guid,
                chatName,
                creator,           // Admin
                creator,           // Primeiro membro
                true,              // isGroup = true
                exitAdminMethodRandom);

        groups.add(chat);
        updatePublicGroupList();        // Notifica todos os clientes
        updateMyChatsList(creator);     // Atualiza "Meus Chats" do criador
        
        // Registra log na GUI do servidor
        if (serverGUI != null) {
            serverGUI.addLog("Novo grupo criado: " + chatName + " por " + creatorUsername);
        }
    }

    /**
     * MÉTODO RMI: Solicita entrada em um grupo público.
     * Adiciona usuário à lista pendingUsers (aguardando aprovação do admin).
     */
    @Override
    public void createInviteGroup(String userName, Chat chatParam) throws RemoteException {
        User userParam = users.stream().filter(user -> user.getName().equals(userName)).findFirst().orElse(null);
        Chat chat = groups.stream().filter(chats -> chats.getName().equals(chatParam.name)).findFirst().orElse(null);
        
        Boolean hasInvite = chat.pendingUsers.contains(userParam);
        Boolean isIn = chat.members.contains(userParam);
        
        // Adiciona apenas se não estiver na lista pendente nem já for membro
        if (!hasInvite && !isIn) {
            chat.pendingUsers.add(userParam);
            Integer indexChat = groups.indexOf(chat);
            groups.set(indexChat, chat);
            updatePublicGroupList();
        }
        System.err.println("Lista de Pedidos" + chat.pendingUsers);
    }

    /**
     * MÉTODO RMI: Admin aceita usuário pendente no grupo.
     * IMPORTANTE PARA APRESENTAÇÃO:
     * - Remove usuário da lista pendingUsers
     * - Adiciona à lista members
     * - Envia callback notifyUserAccepted() ao cliente (RMI bidirecional)
     * - Atualiza "Meus Chats" do usuário aceito
     */
    @Override
    public void acceptInviteGroup(String userName, Chat chatParam) throws RemoteException {
        // Busca o grupo
        Chat chat = groups.stream()
                .filter(chats -> chats.getName().equals(chatParam.name))
                .findFirst()
                .orElse(null);

        // Busca usuário na lista de pendentes
        User userParam = chat.pendingUsers.stream()
                .filter(user -> user.getName().equals(userName))
                .findFirst()
                .orElse(null);

        if (userParam != null) {
            chat.pendingUsers.remove(userParam);  // Remove da lista pendente
            chat.members.add(userParam);          // Adiciona como membro

            Integer indexChat = groups.indexOf(chat);
            groups.set(indexChat, chat);

            // CALLBACK RMI: Notifica o cliente que ele foi aceito (comunicação bidirecional)
            if (userParam.getClient() != null) {
                userParam.getClient().notifyUserAccepted(chatParam.name);
            }

            updatePublicGroupList();
            updateMyChatsList(userParam);
        }
    }

    @Override
    public void removeUserGroup(String userName, Chat chatParam) throws RemoteException {
        Chat chat = groups.stream().filter(chats -> chats.getName().equals(chatParam.name)).findFirst().orElse(null);
        User userParam = chat.members.stream().filter(user -> user.getName().equals(userName)).findFirst().orElse(null);
        int indexUser = chat.members.indexOf(userParam);

        if (userParam != null) {
            chat.members.remove(indexUser);

            Integer indexChat = groups.indexOf(chat);
            groups.set(indexChat, chat);

            updatePublicGroupList();
            updateMyChatsList(userParam);
        }
    }

    @Override
    public void createPrivateChat(String user1, String user2) throws RemoteException {
        UUID guid = UUID.randomUUID();

        User currentUser = users.stream().filter(user -> user.getName().equals(user1)).findFirst().orElse(null);

        User destinationUser = users.stream().filter(user -> user.getName().equals(user2)).findFirst().orElse(null);

        Chat chat = new Chat(
                guid,
                currentUser.getName() + " e " + destinationUser.getName(),
                currentUser,
                currentUser,
                false,
                false,
                List.of(currentUser, destinationUser),
                new ArrayList<>(),
                new ArrayList<>());

        privateGroups.add(chat);

        updateMyChatsList(currentUser);
        updateMyChatsList(destinationUser);
    }

    @Override
    public void leaveGroup(String UserName, Chat chatParam) throws RemoteException {
        User currentUser = users.stream().filter(user -> user.getName().equals(UserName)).findFirst().orElse(null);
        Chat chat = groups.stream().filter(chats -> chats.getName().equals(chatParam.name)).findFirst().orElse(null);
        Messages newMessage = null;
        Messages newMessage2 = null;

        boolean isAdmin = false;
        if (chat.admin == currentUser) {
            isAdmin = true;
        }

        if (!isAdmin) {
            int indexUser = chat.members.indexOf(currentUser);
            chat.members.remove(indexUser);
            newMessage = new Messages(currentUser, "Saiu do grupo!");
            chat.messages.add(newMessage);
            updatePublicGroupList();
            updateMyChatsList(currentUser);
        } else {
            if (chat.exitAdminMethodRandom) {
                if (chat.members.size() > 1) {
                    int indexUser = chat.members.indexOf(currentUser);
                    chat.members.remove(indexUser);
                    chat.admin = chat.members.getFirst();
                    newMessage = new Messages(currentUser, "Saiu do grupo!");
                    chat.messages.add(newMessage);
                    newMessage2 = new Messages(chat.admin, chat.admin.name + " é o novo administrador do grupo!");
                    chat.messages.add(newMessage2);
                    updatePublicGroupList();
                    updateMyChatsList(currentUser);
                } else {
                    // Último membro (admin) saindo - deleta o grupo
                    groups.remove(chat);
                    updatePublicGroupList();
                    updateMyChatsList(currentUser);
                }
            } else {
                // Admin saiu e grupo deve ser deletado
                String groupName = chat.name;
                List<User> membersToNotify = new ArrayList<>(chat.members);
                
                // Remove o grupo
                groups.remove(chat);
                privateGroups.remove(chat);
                
                // Notifica todos os membros que o grupo foi excluído
                for (User member : membersToNotify) {
                    if (!member.equals(currentUser) && member.getClient() != null) {
                        try {
                            member.getClient().notifyGroupDeleted(groupName, "O administrador " + currentUser.name + " saiu e o grupo foi encerrado.");
                        } catch (RemoteException e) {
                            LOGGER.log(Level.WARNING, "Erro ao notificar membro sobre grupo deletado", e);
                        }
                    }
                }
                
                updatePublicGroupList();
                updateMyChatsList(currentUser);
            }
        }

        for (User groupUser : chat.members) {
            if (groupUser.getClient() != null) {
                if (groupUser.getClient().getCurrentChatId().equals(chat.chatId) && newMessage != null) {
                    groupUser.getClient().receiveMessage(newMessage);
                }
                if (groupUser.getClient().getCurrentChatId().equals(chat.chatId) && newMessage2 != null) {
                    groupUser.getClient().receiveMessage(newMessage2);
                }
            }
        }
    }

    @Override
    public void login(String userName, String password, String hostName, String clientServiceName)
            throws RemoteException, MalformedURLException, NotBoundException, InvalidUserOrPasswordException {
        if (userCredentials.containsKey(userName) && PasswordEncryption.verifyPassword(password, userCredentials.get(userName))) {
            IChatClient nextClient = (IChatClient) Naming.lookup("rmi://" + hostName + "/" + clientServiceName);
            users.addElement(new User(userName, nextClient));
            updateUserList();
            if (serverGUI != null) {
                serverGUI.addLog("Usuário " + userName + " conectado");
            }
        } else {
            if (serverGUI != null) {
                serverGUI.addLog("Tentativa de login falhou para: " + userName);
            }
            throw new InvalidUserOrPasswordException();
        }
    }

    @Override
    public void registerUser(String userName, String password)
            throws RemoteException, UserAlreadyRegisteredException {
        if (userCredentials.containsKey(userName)) {
            throw new UserAlreadyRegisteredException();
        }

        // Criptografa a senha antes de armazenar
        String hashedPassword = PasswordEncryption.hashPassword(password);
        userCredentials.put(userName, hashedPassword);
        
        if (serverGUI != null) {
            serverGUI.addLog("Novo usuário registrado: " + userName);
        }
    }

    @Override
    public void notifyUserAccepted(String groupName) throws RemoteException {
        // Este método não precisa fazer nada no servidor.
        // A notificação será enviada diretamente ao cliente.
    }

    private void updateUserList() {
        List<User> currentUsers = getUserList();
        currentUsers.removeIf(user -> user.getClient() == null);
        for (User c : users) {
            try {
                if (c.getClient() != null) {
                    List<User> candidates = new ArrayList<>(currentUsers);
                    candidates.remove(c);
                    c.getClient().updateUserList(candidates);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void updatePublicGroupList() {
        List<User> currentUsers = getUserList();
        currentUsers.removeIf(user -> user.getClient() == null);
        for (User c : users) {
            try {
                if (c.getClient() != null) {
                    c.getClient().updatePublicGroupList(groups);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateMyChatsList(User currentUser) {
        List<Chat> myChats;
        try {
            myChats = getMyChats(currentUser.getName());
            currentUser.getClient().updateChatList(myChats);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private List<User> getUserList() {
        List<User> allUsers = new ArrayList<>(users.size());
        allUsers.addAll(users);
        return allUsers;
    }

    @Override
    public List<User> getCurrentUsers() throws RemoteException {
        return getUserList();
    }

    @Override
    public List<Chat> getAllGroups() throws RemoteException {
        return groups;
    }

    @Override
    public List<Chat> getMyChats(String userName) throws RemoteException {
        List<Chat> myChats = new ArrayList<>();

        for (Chat chat : groups) {
            boolean userFound = chat.members.stream().anyMatch(member -> member.name.equals(userName));
            if (userFound) {
                myChats.add(chat);
            }
        }

        for (Chat chat : privateGroups) {
            boolean userFound = chat.members.stream().anyMatch(member -> member.name.equals(userName));
            if (userFound) {
                myChats.add(chat);
            }
        }

        return myChats;
    }

    @Override
    public void sendFile(String sender, String receiver, byte[] fileData, String fileName) throws RemoteException {
        User recipient = users.stream()
                .filter(user -> user.getName().equals(receiver))
                .findFirst()
                .orElse(null);

        if (recipient != null && recipient.getClient() != null) {
            recipient.getClient().receiveFile(sender, fileName, fileData, fileData.length);
            System.out.println("Arquivo enviado de " + sender + " para " + receiver);
        } else {
            System.out.println("Usuário " + receiver + " não encontrado ou offline.");
        }
    }

    @Override
    public void sendMessage(String user, Chat chatParam, String message, JPanel inputPanel) throws RemoteException {
        User userFound = users.stream().filter(u -> u.name.equals(user)).findFirst().orElse(null);
        Chat chat;
        chat = groups.stream().filter(chats -> chats.getName().equals(chatParam.name)).findFirst()
                .orElse(privateGroups.stream().filter(chats -> chats.getName().equals(chatParam.name)).findFirst()
                        .orElse(null));

        Messages newMessage;

        if (chatParam.isGroup) {
            switch (message) {
                case "/members":
                    JDialog dialog = new JDialog((Frame) null, "Criar novo grupo", true);
                    dialog.setTitle("Lista de pessoas - " + chat.name);
                    dialog.setAlwaysOnTop(true);
                    dialog.setSize(200, 400);
                    JPanel panel = new JPanel();
                    panel.setLayout(new GridLayout());
                    for (User member : chat.members) {
                        JLabel memberName = new JLabel(member.equals(chat.admin) ? "Admin: " : "Usuário: ");
                        memberName.setText(memberName.getText() + member.name + "; ");
                        panel.add(memberName);
                    }
                    dialog.add(panel, BorderLayout.NORTH);
                    dialog.setLocationRelativeTo(null);
                    dialog.setVisible(true);
                    newMessage = null;
                    break;

                case "/invites":
                    if (userFound.equals(chat.admin)) {
                        JDialog dialogInvites = new JDialog((Frame) null, "Criar novo grupo", true);
                        dialogInvites.setTitle("Lista de Pedidos - " + chat.name);
                        dialogInvites.setAlwaysOnTop(true);
                        dialogInvites.setSize(200, 400);
                        JPanel panelInvites = new JPanel();
                        panelInvites.setLayout(new GridLayout());
                        GridBagConstraints constraints = new GridBagConstraints();
                        constraints.fill = GridBagConstraints.HORIZONTAL;
                        constraints.gridwidth = 2;
                        constraints.gridx = 0;
                        constraints.gridy = 0;
                        for (User member : chat.pendingUsers) {
                            JLabel memberName = new JLabel("Nome do usuário: " + member.name + "; ");
                            panelInvites.add(memberName, constraints);
                            constraints.gridy++;
                        }
                        dialogInvites.add(panelInvites, BorderLayout.NORTH);
                        dialogInvites.setLocationRelativeTo(null);
                        dialogInvites.setVisible(true);
                        newMessage = null;
                    } else {
                        newMessage = new Messages(userFound, message);
                        chat.messages.add(newMessage);
                    }
                    break;

                case "/exit":
                    JDialog dialogExit = new JDialog((Frame) null, true);
                    dialogExit.setTitle("Sair do grupo " + chat.name + " ?");
                    dialogExit.setAlwaysOnTop(true);
                    dialogExit.setSize(300, 300);
                    JPanel panelExit = new JPanel();
                    panelExit.setLayout(new GridLayout());
                    JButton confirmButton = new JButton("Confirmar");
                    confirmButton.addActionListener(e -> {
                        try {
                            leaveGroup(userFound.name, chat);
                            dialogExit.dispose();
                        } catch (RemoteException e1) {
                            e1.printStackTrace();
                        }
                    });

                    JButton cancelButton = new JButton("Cancelar");
                    cancelButton.addActionListener(e -> {
                        dialogExit.dispose();
                    });

                    panelExit.add(confirmButton);
                    panelExit.add(cancelButton);
                    dialogExit.add(panelExit, BorderLayout.NORTH);
                    dialogExit.setLocationRelativeTo(null);
                    dialogExit.setVisible(true);
                    newMessage = null;
                    break;

                default:
                    String isCommand = message.substring(0, 1);
                    if (isCommand.equals("/")) {
                        message = message + " ";
                        try {
                            String command = message.substring(0, message.indexOf(" "));
                            System.err.println("Comand " + command);
                            String username = message.substring(message.indexOf(" "));
                            if (command.trim().equals("/accept")) {
                                if (userFound.equals(chat.admin)) {
                                    System.err.println("Usuário " + username);
                                    User userToAccept = chat.pendingUsers.stream()
                                            .filter(u -> u.name.equals(username.trim())).findFirst().orElse(null);
                                    if (userToAccept != null) {
                                        this.acceptInviteGroup(userToAccept.name, chat);
                                        newMessage = new Messages(userFound, "Usuário " + userToAccept.name
                                                + " Foi aceito ao grupo pelo administrador.");
                                        chat.messages.add(newMessage);
                                    } else {
                                        JOptionPane.showMessageDialog(inputPanel, "Usuário inválido!", "Erro",
                                                JOptionPane.ERROR_MESSAGE);
                                        newMessage = new Messages(userFound, message);
                                        chat.messages.add(newMessage);
                                    }
                                } else {
                                    newMessage = new Messages(userFound, message);
                                    chat.messages.add(newMessage);
                                }
                            } else if (command.trim().equals("/ban")) {
                                if (userFound.equals(chat.admin)) {
                                    System.err.println("Usuário " + username);
                                    User userToRemove = chat.members.stream()
                                            .filter(u -> u.name.equals(username.trim())).findFirst().orElse(null);
                                    if (userToRemove != null && userToRemove != userFound) {
                                        this.removeUserGroup(userToRemove.name, chat);
                                        newMessage = new Messages(userFound, "Usuário " + userToRemove.name
                                                + " Foi removido do grupo pelo administrador");
                                        chat.messages.add(newMessage);
                                    } else {
                                        JOptionPane.showMessageDialog(inputPanel, "Erro ao remover usuário!", "Erro",
                                                JOptionPane.ERROR_MESSAGE);
                                        newMessage = new Messages(userFound, message);
                                        chat.messages.add(newMessage);
                                    }
                                } else {
                                    newMessage = new Messages(userFound, message);
                                    chat.messages.add(newMessage);
                                }
                            } else {
                                newMessage = new Messages(userFound, message);
                                chat.messages.add(newMessage);
                            }
                        } catch (RemoteException e) {
                            newMessage = new Messages(userFound, message);
                            chat.messages.add(newMessage);
                        }
                    } else {
                        newMessage = new Messages(userFound, message);
                        chat.messages.add(newMessage);
                    }
                    break;
            }

            for (User groupUser : chat.members) {
                if (groupUser.getClient() != null) {
                    if (groupUser.getClient().getCurrentChatId().equals(chat.chatId) && newMessage != null) {
                        groupUser.getClient().receiveMessage(newMessage);
                    }
                }
            }

        } else {
            Chat privateGroup = privateGroups.stream()
                    .filter(other -> chatParam.getChatId().equals(other.getChatId()))
                    .findFirst()
                    .orElse(null);
            newMessage = new Messages(userFound, message);

            if (privateGroup != null) {
                privateGroup.messages.add(newMessage);
            }

            for (User groupUser : privateGroup.members) {
                if (groupUser.getClient() != null && groupUser.getClient().getCurrentChatId() != null) {
                    if (groupUser.getClient().getCurrentChatId().equals(privateGroup.chatId) && newMessage != null) {
                        groupUser.getClient().receiveMessage(newMessage);
                    }
                }
            }
        }
    }
}