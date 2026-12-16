package com.aliakseis.taskmanagement.service;

public interface EmailService {
    void send(String to, String subject, String text);
}
