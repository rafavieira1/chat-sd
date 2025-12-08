package com.edu.utfpr.server;

// ========================================
// INTERFACE RMI DO SERVIDOR
// ========================================
// Esta interface define o CONTRATO entre cliente e servidor.
// Todos os métodos aqui são REMOTOS (podem ser chamados via RMI).
// 
// Principais métodos:
// - registerUser / login: Autenticação
// - createChatGroup / createPrivateChat: Criação de chats
// - sendMessage / sendFile: Comunicação
// - createInviteGroup / acceptInviteGroup: Sistema de aprovação
// - getCurrentUsers / getAllGroups: Listagens
// 
// Observação: RemoteException DEVE ser declarada em todos os métodos RMI
// ========================================

import com.edu.utfpr.core.entities.Chat;
import com.edu.utfpr.core.entities.User;
import com.edu.utfpr.core.exceptions.InvalidUserOrPasswordException;
import com.edu.utfpr.core.exceptions.UserAlreadyRegisteredException;

import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import javax.swing.JPanel;

/**
 * Interface RMI do servidor WhatsUT.
 * Define todos os métodos remotos que clientes podem invocar.
 */
public interface IChatServer extends Remote {

        void createChatGroup(String chatName, String creator, boolean exitAdminMethod)
                        throws RemoteException;

        void createPrivateChat(String user1, String user2) throws RemoteException;

        void sendMessage(String user, Chat chat, String message, JPanel inputPanel) throws RemoteException;

        void registerUser(String userName, String password)
                        throws RemoteException, UserAlreadyRegisteredException;

        void login(String userName, String password, String hostName, String clientServiceName)
                        throws RemoteException, MalformedURLException, NotBoundException,
                        InvalidUserOrPasswordException;

        void createInviteGroup(String userName, Chat chat) throws RemoteException;

        void acceptInviteGroup(String userName, Chat chat) throws RemoteException;

        void removeUserGroup(String userName, Chat chatParam) throws RemoteException;

        void leaveGroup(String UserName, Chat chat) throws RemoteException;

        List<User> getCurrentUsers() throws RemoteException;

        List<Chat> getAllGroups() throws RemoteException;

        List<Chat> getMyChats(String userName) throws RemoteException;

        void sendFile(String sender, String receiver, byte[] fileData, String fileName) throws RemoteException;

        void notifyUserAccepted(String groupName) throws RemoteException;


}
