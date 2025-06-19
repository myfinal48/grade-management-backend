package com._projects.grade.util.email;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
    void sendEmailWithAttachment(String to, String subject, String body, byte[] pdfAttachment, String attachmentFileName);
}
