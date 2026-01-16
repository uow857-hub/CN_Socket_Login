package com.entity;

import java.sql.Timestamp;

/**
 * 消息实体类，对应数据库 messages 表
 */
public class Message {
    private int id;             // 消息唯一ID
    private String sender;      // 发送者用户名
    private String receiver;    // 接收者用户名（"ALL"代表广播）
    private String content;     // 消息内容
    private Timestamp sendTime; // 发送时间

    public Message() {}

    public Message(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
    }

    // Getter 和 Setter 方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getReceiver() { return receiver; }
    public void setReceiver(String receiver) { this.receiver = receiver; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Timestamp getSendTime() { return sendTime; }
    public void setSendTime(Timestamp sendTime) { this.sendTime = sendTime; }
}