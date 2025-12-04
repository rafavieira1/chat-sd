package com.edu.utfpr.core.entities;

import java.io.Serializable;

public class Messages implements Serializable {
    public User sender;
    public String content;
    
    public Messages() {}
    
    public Messages(User sender, String content) {
        this.sender = sender;
        this.content = content;
    }
    
    public User getSender() {
        return sender;
    }
    
    public void setSender(User sender) {
        this.sender = sender;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
}
