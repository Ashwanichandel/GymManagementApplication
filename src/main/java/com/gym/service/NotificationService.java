package com.gym.service;

import com.gym.entity.Booking;
import com.gym.entity.Member;
import com.gym.entity.Payment;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.gym.name}")
    private String gymName;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    // ── Payment confirmation ──────────────────────────────────────────────────

    @Async
    public void sendPaymentConfirmation(Member member, Payment payment) {
        if (member.getEmail() == null || member.getEmail().isBlank()) return;

        String subject = gymName + " – Payment Confirmation #" + payment.getInvoiceNumber();
        String body = buildPaymentEmailBody(member, payment);

        sendHtmlEmail(member.getEmail(), subject, body);
    }

    // ── Booking confirmation ──────────────────────────────────────────────────

    @Async
    public void sendBookingConfirmation(Member member, Booking booking) {
        if (member.getEmail() == null || member.getEmail().isBlank()) return;

        String subject = gymName + " – Booking Confirmed #" + booking.getId();
        String body = buildBookingEmailBody(member, booking);

        sendHtmlEmail(member.getEmail(), subject, body);
    }

    // ── Expiry reminder ───────────────────────────────────────────────────────

    @Async
    public void sendExpiryReminder(Member member, int daysLeft) {
        if (member.getEmail() == null || member.getEmail().isBlank()) return;

        String subject = gymName + " – Membership Expiring in " + daysLeft + " day(s)";
        String body = """
                <html><body style="font-family:Arial,sans-serif;color:#333;">
                <h2 style="color:#e53935;">Membership Expiry Reminder</h2>
                <p>Dear %s,</p>
                <p>Your <strong>%s</strong> membership at <strong>%s</strong> is expiring in
                <strong>%d day(s)</strong> on <strong>%s</strong>.</p>
                <p>Please visit us or contact us to renew your membership and continue enjoying
                all gym facilities without interruption.</p>
                <p style="color:#888;">– Team %s</p>
                </body></html>
                """.formatted(
                member.getFirstName(),
                member.getMembershipPlan(),
                gymName,
                daysLeft,
                member.getExpiryDate().format(DATE_FMT),
                gymName
        );

        sendHtmlEmail(member.getEmail(), subject, body);
    }

    // ── Bulk reminders ────────────────────────────────────────────────────────

    @Async
    public void sendBulkExpiryReminders(List<Member> members, int daysLeft) {
        members.forEach(m -> sendExpiryReminder(m, daysLeft));
    }

    // ── Welcome email ─────────────────────────────────────────────────────────

    @Async
    public void sendWelcomeEmail(Member member) {
        if (member.getEmail() == null || member.getEmail().isBlank()) return;

        String subject = "Welcome to " + gymName + "!";
        String body = """
                <html><body style="font-family:Arial,sans-serif;color:#333;">
                <h2 style="color:#43a047;">Welcome to %s!</h2>
                <p>Dear %s,</p>
                <p>We are thrilled to have you as a member of <strong>%s</strong>!</p>
                <p><strong>Member Code:</strong> %s<br>
                <strong>Membership Plan:</strong> %s<br>
                <strong>Valid Until:</strong> %s</p>
                <p>Show your member code or QR code at reception to check in. Enjoy your workouts!</p>
                <p style="color:#888;">– Team %s</p>
                </body></html>
                """.formatted(
                gymName, member.getFirstName(), gymName,
                member.getMemberCode(),
                member.getMembershipPlan(),
                member.getExpiryDate() != null ? member.getExpiryDate().format(DATE_FMT) : "N/A",
                gymName
        );

        sendHtmlEmail(member.getEmail(), subject, body);
    }

    // ── Core send methods ─────────────────────────────────────────────────────

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private void sendPlainEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send plain email to {}: {}", to, e.getMessage());
        }
    }

    // ── Email body builders ───────────────────────────────────────────────────

    private String buildPaymentEmailBody(Member member, Payment payment) {
        return """
                <html><body style="font-family:Arial,sans-serif;color:#333;max-width:600px;">
                <h2 style="color:#1565C0;">Payment Confirmation</h2>
                <p>Dear <strong>%s</strong>,</p>
                <p>Your payment has been received successfully. Details below:</p>
                <table style="border-collapse:collapse;width:100%%;margin:16px 0;">
                  <tr style="background:#e3f2fd;"><td style="padding:8px;border:1px solid #ccc;"><b>Invoice No</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">%s</td></tr>
                  <tr><td style="padding:8px;border:1px solid #ccc;"><b>Transaction ID</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">%s</td></tr>
                  <tr style="background:#e3f2fd;"><td style="padding:8px;border:1px solid #ccc;"><b>Amount</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">₹%s</td></tr>
                  <tr><td style="padding:8px;border:1px solid #ccc;"><b>Payment Method</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">%s</td></tr>
                  <tr style="background:#e3f2fd;"><td style="padding:8px;border:1px solid #ccc;"><b>Plan</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">%s</td></tr>
                  <tr><td style="padding:8px;border:1px solid #ccc;"><b>Valid Until</b></td>
                    <td style="padding:8px;border:1px solid #ccc;">%s</td></tr>
                </table>
                <p>Thank you for being a valued member of <strong>%s</strong>!</p>
                <p style="color:#888;">– Team %s</p>
                </body></html>
                """.formatted(
                member.getFirstName(),
                payment.getInvoiceNumber(),
                payment.getTransactionId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getMembershipPlan(),
                payment.getPlanEndDate() != null ? payment.getPlanEndDate().format(DATE_FMT) : "N/A",
                gymName, gymName
        );
    }

    private String buildBookingEmailBody(Member member, Booking booking) {
        String slotInfo = booking.getGymSlot() != null
                ? "Gym Slot: " + booking.getGymSlot().getName() + " on " + booking.getGymSlot().getDate()
                : "Trainer Session";
        return """
                <html><body style="font-family:Arial,sans-serif;color:#333;">
                <h2 style="color:#2e7d32;">Booking Confirmed!</h2>
                <p>Dear <strong>%s</strong>,</p>
                <p>Your booking has been confirmed.</p>
                <p><strong>Booking ID:</strong> %d<br>
                <strong>Type:</strong> %s<br>
                <strong>Details:</strong> %s<br>
                <strong>Status:</strong> %s</p>
                <p>See you at <strong>%s</strong>! 💪</p>
                <p style="color:#888;">– Team %s</p>
                </body></html>
                """.formatted(
                member.getFirstName(),
                booking.getId(),
                booking.getBookingType(),
                slotInfo,
                booking.getStatus(),
                gymName, gymName
        );
    }
}