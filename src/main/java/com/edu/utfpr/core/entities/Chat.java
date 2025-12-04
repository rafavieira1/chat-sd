package com.edu.utfpr.core.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Chat implements Serializable {
    public UUID chatId;
    public String name;

    public User admin;
    public User created_by;

    public Boolean isGroup;
    public Boolean exitAdminMethodRandom;

    public List<User> members = new ArrayList<>();

    public List<User> pendingUsers = new ArrayList<>();

    public List<Messages> messages = new ArrayList<>();

    public Chat() {}

    public Chat(UUID chatId, String name, User _admin, User created_by, Boolean isGroup,
            Boolean exitAdminMethodRandom) {
        this.chatId = chatId;
        this.name = name;
        this.admin = _admin;
        this.created_by = created_by;
        this.isGroup = isGroup;
        this.exitAdminMethodRandom = exitAdminMethodRandom;

        Messages First = new Messages(created_by, "Utilize o comando /help para listar os comandos possiveis no chat.");

        this.messages.add(First);
        this.members.add(_admin);
    }
    
    public Chat(UUID chatId, String name, User _admin, User created_by, Boolean isGroup,
            Boolean exitAdminMethodRandom, List<User> members, List<User> pendingUsers, List<Messages> messages) {
        this.chatId = chatId;
        this.name = name;
        this.admin = _admin;
        this.created_by = created_by;
        this.isGroup = isGroup;
        this.exitAdminMethodRandom = exitAdminMethodRandom;
        this.members = members;
        this.pendingUsers = pendingUsers;
        this.messages = messages;
    }
    
    public UUID getChatId() {
        return chatId;
    }
    
    public void setChatId(UUID chatId) {
        this.chatId = chatId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public User getAdmin() {
        return admin;
    }
    
    public void setAdmin(User admin) {
        this.admin = admin;
    }
    
    public User getCreated_by() {
        return created_by;
    }
    
    public void setCreated_by(User created_by) {
        this.created_by = created_by;
    }
    
    public Boolean getIsGroup() {
        return isGroup;
    }
    
    public void setIsGroup(Boolean isGroup) {
        this.isGroup = isGroup;
    }
    
    public Boolean getExitAdminMethodRandom() {
        return exitAdminMethodRandom;
    }
    
    public void setExitAdminMethodRandom(Boolean exitAdminMethodRandom) {
        this.exitAdminMethodRandom = exitAdminMethodRandom;
    }
    
    public List<User> getMembers() {
        return members;
    }
    
    public void setMembers(List<User> members) {
        this.members = members;
    }
    
    public List<User> getPendingUsers() {
        return pendingUsers;
    }
    
    public void setPendingUsers(List<User> pendingUsers) {
        this.pendingUsers = pendingUsers;
    }
    
    public List<Messages> getMessages() {
        return messages;
    }
    
    public void setMessages(List<Messages> messages) {
        this.messages = messages;
    }
}
