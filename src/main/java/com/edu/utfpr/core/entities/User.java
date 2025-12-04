package com.edu.utfpr.core.entities;

import java.io.Serializable;

import com.edu.utfpr.client.IChatClient;

public class User implements Serializable {
    public String name;
    public IChatClient client;
    
    public User() {}
    
    public User(String name, IChatClient client) {
        this.name = name;
        this.client = client;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public IChatClient getClient() {
        return client;
    }
    
    public void setClient(IChatClient client) {
        this.client = client;
    }
}
