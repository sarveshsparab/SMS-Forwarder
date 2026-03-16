package com.smsforwarder;

import android.util.Log;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender {
    private static final String TAG = "EmailSender";
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    private final String senderEmail;
    private final String senderPassword;

    public EmailSender(String email, String password) {
        this.senderEmail = email;
        this.senderPassword = password;
    }

    /**
     * Send an email with SMS details
     *
     * @param destinationEmail Email address to send to
     * @param smsFrom Sender's phone number
     * @param smsBody SMS message body
     * @param timestamp Timestamp of the SMS
     * @return true if sent successfully, false otherwise
     */
    public boolean sendEmail(String destinationEmail, String smsFrom, String smsBody, String timestamp) {
        try {
            // Configure SMTP properties
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.ssl.trust", SMTP_HOST);

            // Create session with authentication
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });

            // Create message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinationEmail));
            message.setSubject("SMS from " + smsFrom);

            // Format email body
            StringBuilder emailBody = new StringBuilder();
            emailBody.append("You received a new SMS:\n\n");
            emailBody.append("From: ").append(smsFrom).append("\n");
            emailBody.append("Time: ").append(timestamp).append("\n");
            emailBody.append("Message:\n").append(smsBody);

            message.setText(emailBody.toString());

            // Send email
            Transport.send(message);

            Log.i(TAG, "Email sent successfully to " + destinationEmail + " for SMS from " + smsFrom);
            return true;

        } catch (MessagingException e) {
            Log.e(TAG, "Failed to send email", e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error sending email", e);
            return false;
        }
    }

    /**
     * Send a test email to verify configuration
     */
    public boolean sendTestEmail(String destinationEmail) {
        return sendEmail(
            destinationEmail,
            "Test",
            "This is a test message from SMS Forwarder app. Your configuration is working correctly!",
            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date())
        );
    }
}
