package tn.esprit.services;

import tn.esprit.tools.MailService;

import java.util.logging.Logger;

public class RendezVousEmailService {

    private static final Logger LOGGER = Logger.getLogger(RendezVousEmailService.class.getName());

    public record AppointmentConfirmationDetails(
            String professorName,
            String studentName,
            String meetingDateTime,
            String duration,
            String locationOrMeetingLink,
            String courseName
    ) {
    }

    public void sendAppointmentConfirmedEmail(
            String studentEmail,
            AppointmentConfirmationDetails details
    ) throws Exception {
        String subject = "Your appointment has been confirmed ✅";
        String body = buildConfirmedBody(details);
        sendHtml(studentEmail, subject, body);
    }

    public void sendAppointmentDeclinedEmail(
            String studentEmail,
            String professorFullName,
            String requestedDateTime,
            String refusalReason
    ) throws Exception {
        String subject = "Your appointment request was declined ❌";
        String body = buildDeclinedBody(professorFullName, requestedDateTime, refusalReason);
        sendHtml(studentEmail, subject, toSimpleHtml(body));
    }

    private void sendHtml(String recipient, String subject, String htmlBody) throws Exception {
        String to = trimToNull(recipient);
        if (to == null) {
            throw new IllegalArgumentException("Student email is missing.");
        }
        LOGGER.info(() -> "Preparing rendez-vous email notification to " + to + " with subject: " + subject);
        MailService.sendHtml(to, subject, htmlBody);
    }

    private String buildConfirmedBody(AppointmentConfirmationDetails rawDetails) {
        AppointmentConfirmationDetails details = rawDetails == null
                ? new AppointmentConfirmationDetails(null, null, null, null, null, null)
                : rawDetails;

        String professor = normalize(details.professorName(), "your professor");
        String student = normalize(details.studentName(), "student");
        String dateTime = normalize(details.meetingDateTime(), "the scheduled date/time");
        String duration = normalize(details.duration(), "not specified");
        String location = normalize(details.locationOrMeetingLink(), "the meeting location or link will be shared soon");
        String course = normalize(details.courseName(), "not specified");

        return """
                <div style="margin:0;padding:0;background:#f4f7fb;font-family:Segoe UI,Arial,sans-serif;color:#0f172a;">
                  <div style="max-width:640px;margin:0 auto;padding:28px 18px;">
                    <div style="background:#2f5cc8;border-radius:18px 18px 0 0;padding:24px 28px;color:#ffffff;">
                      <div style="font-size:28px;font-weight:800;letter-spacing:.2px;">SkillORA</div>
                      <div style="font-size:16px;margin-top:8px;">Your appointment has been confirmed</div>
                    </div>
                    <div style="background:#ffffff;border:1px solid #d2dff3;border-top:0;border-radius:0 0 18px 18px;padding:26px 28px;line-height:1.6;">
                      <p style="font-size:16px;margin:0 0 14px 0;">Hello %s,</p>
                      <p style="font-size:15px;margin:0 0 20px 0;">Good news. Your rendez-vous request has been confirmed. Here are the appointment details:</p>
                      <table style="width:100%%;border-collapse:collapse;font-size:14px;">
                        %s
                        %s
                        %s
                        %s
                        %s
                        %s
                        %s
                      </table>
                      <p style="font-size:14px;margin:22px 0 0 0;">Please be ready a few minutes before the appointment.</p>
                      <p style="font-size:14px;margin:22px 0 0 0;">Best regards,<br><strong>SkillORA Team</strong></p>
                    </div>
                  </div>
                </div>
                """.formatted(
                escapeHtml(student),
                detailRow("Professor name", professor),
                detailRow("Student name", student),
                detailRow("Date and time", dateTime),
                detailRow("Duration", duration),
                detailRow("Location or meeting link", location),
                detailRow("Course name", course),
                detailRow("Status", "Confirmed")
        );
    }

    private String buildDeclinedBody(String professorFullName, String requestedDateTime, String refusalReason) {
        String professor = normalize(professorFullName, "your professor");
        String dateTime = normalize(requestedDateTime, "the requested date/time");
        String reason = normalize(refusalReason, "No reason provided.");
        return "Hello,\n\n"
                + "Your rendez-vous request was declined.\n\n"
                + "Professor: " + professor + "\n"
                + "Requested date & time: " + dateTime + "\n"
                + "Reason: " + reason + "\n\n"
                + "Please book another available slot.\n\n"
                + "Best regards,\nSkillOra Team";
    }

    private String normalize(String value, String fallback) {
        String cleaned = trimToNull(value);
        return cleaned == null ? fallback : cleaned;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String detailRow(String label, String value) {
        return """
                <tr>
                  <td style="padding:10px 12px;border:1px solid #dce6f7;background:#f1f5fb;color:#4e6491;font-weight:700;width:38%%;">%s</td>
                  <td style="padding:10px 12px;border:1px solid #dce6f7;color:#0f2a5f;font-weight:600;">%s</td>
                </tr>
                """.formatted(escapeHtml(label), escapeHtml(value));
    }

    private String toSimpleHtml(String body) {
        String escaped = normalize(body, "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<div style=\"font-family:Segoe UI,Arial,sans-serif;color:#0f172a;line-height:1.6;\">"
                + escaped.replace("\n", "<br>")
                + "</div>";
    }

    private String escapeHtml(String raw) {
        return normalize(raw, "")
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
