package com.edu.utfpr.server;

import java.io.*;
import java.util.Properties;

/**
 * Classe para gerenciar configurações do servidor.
 * As configurações são salvas em um arquivo server.properties.
 */
public class ServerConfig {
    private static final String CONFIG_FILE = "server.properties";
    private final Properties properties;
    
    // Valores padrão
    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "1099";
    private static final String DEFAULT_SERVICE_NAME = "GroupChatService";
    private static final String DEFAULT_MAX_FILE_SIZE = "10485760"; // 10 MB
    private static final String DEFAULT_MAX_GROUP_MEMBERS = "50";
    private static final String DEFAULT_SESSION_TIMEOUT = "3600000"; // 1 hora em ms
    
    public ServerConfig() {
        properties = new Properties();
        loadConfig();
    }
    
    /**
     * Carrega as configurações do arquivo. Se não existir, cria com valores padrão.
     */
    private void loadConfig() {
        File configFile = new File(CONFIG_FILE);
        
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                properties.load(fis);
            } catch (IOException e) {
                System.err.println("Erro ao carregar configurações: " + e.getMessage());
                setDefaultValues();
            }
        } else {
            setDefaultValues();
            saveConfig();
        }
    }
    
    /**
     * Define valores padrão para as configurações.
     */
    private void setDefaultValues() {
        properties.setProperty("server.host", DEFAULT_HOST);
        properties.setProperty("server.port", DEFAULT_PORT);
        properties.setProperty("server.service.name", DEFAULT_SERVICE_NAME);
        properties.setProperty("server.max.file.size", DEFAULT_MAX_FILE_SIZE);
        properties.setProperty("server.max.group.members", DEFAULT_MAX_GROUP_MEMBERS);
        properties.setProperty("server.session.timeout", DEFAULT_SESSION_TIMEOUT);
    }
    
    /**
     * Salva as configurações no arquivo.
     */
    public void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "WhatsUT Server Configuration");
        } catch (IOException e) {
            System.err.println("Erro ao salvar configurações: " + e.getMessage());
        }
    }
    
    // Getters
    public String getHost() {
        return properties.getProperty("server.host", DEFAULT_HOST);
    }
    
    public int getPort() {
        return Integer.parseInt(properties.getProperty("server.port", DEFAULT_PORT));
    }
    
    public String getServiceName() {
        return properties.getProperty("server.service.name", DEFAULT_SERVICE_NAME);
    }
    
    public long getMaxFileSize() {
        return Long.parseLong(properties.getProperty("server.max.file.size", DEFAULT_MAX_FILE_SIZE));
    }
    
    public int getMaxGroupMembers() {
        return Integer.parseInt(properties.getProperty("server.max.group.members", DEFAULT_MAX_GROUP_MEMBERS));
    }
    
    public long getSessionTimeout() {
        return Long.parseLong(properties.getProperty("server.session.timeout", DEFAULT_SESSION_TIMEOUT));
    }
    
    // Setters
    public void setHost(String host) {
        properties.setProperty("server.host", host);
    }
    
    public void setPort(int port) {
        properties.setProperty("server.port", String.valueOf(port));
    }
    
    public void setServiceName(String serviceName) {
        properties.setProperty("server.service.name", serviceName);
    }
    
    public void setMaxFileSize(long maxFileSize) {
        properties.setProperty("server.max.file.size", String.valueOf(maxFileSize));
    }
    
    public void setMaxGroupMembers(int maxGroupMembers) {
        properties.setProperty("server.max.group.members", String.valueOf(maxGroupMembers));
    }
    
    public void setSessionTimeout(long sessionTimeout) {
        properties.setProperty("server.session.timeout", String.valueOf(sessionTimeout));
    }
}
