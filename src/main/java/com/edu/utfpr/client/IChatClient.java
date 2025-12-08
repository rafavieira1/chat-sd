package com.edu.utfpr.client;

// ========================================
// INTERFACE RMI DO CLIENTE - CALLBACKS
// ========================================
// Esta interface permite COMUNICAÇÃO BIDIRECIONAL no RMI.
// O servidor pode CHAMAR métodos no cliente através de callbacks.
// 
// Casos de uso dos callbacks:
// - updateUserList: Notifica sobre novo usuário conectado
// - updatePublicGroupList: Atualiza lista de grupos públicos
// - receiveMessage: Recebe mensagem de outro usuário
// - notifyUserAccepted: Notifica aprovação em grupo
// - notifyGroupDeleted: Notifica exclusão de grupo
// 
// Sem callbacks, o cliente precisaria fazer polling (consultas periódicas).
// Com callbacks, o servidor ENVIA notificações instantâneas.
// ========================================

import com.edu.utfpr.core.entities.Chat;
import com.edu.utfpr.core.entities.Messages;
import com.edu.utfpr.core.entities.User;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.UUID;

/**
 * Interface RMI de callbacks do cliente.
 * Permite que o servidor notifique clientes sobre eventos em tempo real.
 */
public interface IChatClient extends Remote {
    UUID getCurrentChatId() throws RemoteException;

    void updateUserList(List<User> currentUsers) throws RemoteException;

    void updatePublicGroupList(List<Chat> groups) throws RemoteException;

    void updateChatList(List<Chat> MyChats) throws RemoteException;

    void receiveMessage(Messages message) throws RemoteException;

    void sendInviteAdmin(String userName, Chat chat) throws RemoteException;

    void receiveFile(String sender, String fileName, byte[] fileData, int length) throws RemoteException;

    void notifyUserAccepted(String groupName) throws RemoteException;

    void notifyGroupDeleted(String groupName, String reason) throws RemoteException;

}
