package com._projects.grade.service.core;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
    void sendEmailWithAttachment(String to, String subject, String body, byte[] pdfAttachment, String attachmentFileName);
}
