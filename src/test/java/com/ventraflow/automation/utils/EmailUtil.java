package com.ventraflow.automation.utils;

import com.ventraflow.automation.listeners.TestFailureListener.TestFailureInfo;
import com.ventraflow.automation.listeners.TestSuiteCompletionListener.TestSuiteSummary;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailUtil {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "srivastavam971@gmail.com";
    // Note: Gmail App Password required (not regular password)
    // Generate from: https://myaccount.google.com/apppasswords
    // Add to config.properties as: email.password=your-app-password
    private static final String FROM_PASSWORD = ConfigReader.get("email.password", "your-app-password-here");

    /**
     * Send email notification when test fails with comprehensive details
     * @param toEmail Recipient email address
     * @param failureInfo Complete test failure information
     */
    public static void sendTestFailureEmail(String toEmail, TestFailureInfo failureInfo) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.ssl.trust", SMTP_HOST);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    // Note: Use Gmail App Password, not regular password
                    // Generate from: https://myaccount.google.com/apppasswords
                    return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🚨 Test Failure Alert: " + failureInfo.getFullTestName());
            
            String emailBody = buildProfessionalEmailBody(failureInfo);
            message.setContent(emailBody, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("✅ Test failure email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send email notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Build professional HTML email body with comprehensive test failure details
     */
    private static String buildProfessionalEmailBody(TestFailureInfo info) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<style>");
        html.append("* { margin: 0; padding: 0; box-sizing: border-box; }");
        html.append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; line-height: 1.6; color: #333333; background-color: #f4f4f4; margin: 0; padding: 20px; }");
        html.append(".container { max-width: 950px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.15); overflow: hidden; }");
        html.append(".header { background: linear-gradient(135deg, #dc3545 0%, #c82333 50%, #bd2130 100%); color: white; padding: 40px 30px; text-align: center; }");
        html.append(".header h1 { margin: 0 0 10px 0; font-size: 28px; font-weight: 700; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }");
        html.append(".header p { margin: 0; opacity: 0.95; font-size: 15px; font-weight: 400; }");
        html.append(".content { padding: 35px 30px; }");
        html.append(".section { margin-bottom: 35px; background-color: #fafafa; border-radius: 8px; padding: 25px; border: 1px solid #e9ecef; }");
        html.append(".section:last-child { margin-bottom: 0; }");
        html.append(".section-title { font-size: 20px; font-weight: 700; color: #dc3545; margin-bottom: 20px; padding-bottom: 12px; border-bottom: 3px solid #dc3545; display: flex; align-items: center; gap: 10px; }");
        html.append(".info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 18px; margin-top: 15px; }");
        html.append(".info-item { background: linear-gradient(to bottom, #ffffff 0%, #f8f9fa 100%); padding: 18px; border-radius: 6px; border-left: 4px solid #dc3545; box-shadow: 0 2px 4px rgba(0,0,0,0.05); transition: transform 0.2s; }");
        html.append(".info-item:hover { transform: translateY(-2px); box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
        html.append(".info-label { font-weight: 700; color: #6c757d; font-size: 11px; text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 8px; }");
        html.append(".info-value { color: #212529; font-size: 15px; word-break: break-word; line-height: 1.5; }");
        html.append(".info-value code { background-color: #f8f9fa; padding: 3px 8px; border-radius: 4px; font-family: 'Courier New', monospace; font-size: 13px; color: #dc3545; border: 1px solid #dee2e6; }");
        html.append(".error-box { background: linear-gradient(135deg, #fff5f5 0%, #ffeaea 100%); border: 2px solid #dc3545; border-radius: 8px; padding: 20px; margin: 20px 0; box-shadow: 0 2px 8px rgba(220, 53, 69, 0.1); }");
        html.append(".error-box .error-header { font-weight: 700; color: #dc3545; font-size: 14px; margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }");
        html.append(".error-box pre { background-color: #ffffff; padding: 18px; border-radius: 6px; overflow-x: auto; font-family: 'Courier New', 'Monaco', monospace; font-size: 13px; line-height: 1.6; margin: 12px 0 0 0; white-space: pre-wrap; word-wrap: break-word; border: 1px solid #f1c2c2; color: #721c24; }");
        html.append(".stacktrace { background-color: #2d3748; border: 2px solid #1a202c; border-radius: 8px; padding: 20px; margin: 20px 0; max-height: 500px; overflow-y: auto; box-shadow: inset 0 2px 4px rgba(0,0,0,0.3); }");
        html.append(".stacktrace pre { margin: 0; font-family: 'Courier New', 'Monaco', monospace; font-size: 12px; line-height: 1.5; color: #e2e8f0; background: transparent; }");
        html.append(".stacktrace::-webkit-scrollbar { width: 10px; }");
        html.append(".stacktrace::-webkit-scrollbar-track { background: #1a202c; border-radius: 5px; }");
        html.append(".stacktrace::-webkit-scrollbar-thumb { background: #4a5568; border-radius: 5px; }");
        html.append(".stacktrace::-webkit-scrollbar-thumb:hover { background: #718096; }");
        html.append(".footer { background: linear-gradient(to bottom, #f8f9fa 0%, #e9ecef 100%); padding: 25px 30px; text-align: center; font-size: 13px; color: #6c757d; border-top: 2px solid #dee2e6; }");
        html.append(".footer p { margin: 8px 0; }");
        html.append(".footer strong { color: #495057; font-weight: 600; }");
        html.append(".badge { display: inline-block; padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; }");
        html.append(".badge-failure { background: linear-gradient(135deg, #dc3545 0%, #c82333 100%); color: white; box-shadow: 0 2px 4px rgba(220, 53, 69, 0.3); }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 20px 0; background-color: #ffffff; border-radius: 6px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }");
        html.append("table tr:nth-child(even) { background-color: #f8f9fa; }");
        html.append("table tr:hover { background-color: #e9ecef; }");
        html.append("table td { padding: 14px 18px; border-bottom: 1px solid #dee2e6; }");
        html.append("table tr:last-child td { border-bottom: none; }");
        html.append("table td:first-child { font-weight: 700; color: #495057; width: 220px; background-color: #f8f9fa; }");
        html.append("table td:last-child { color: #212529; font-family: 'Courier New', monospace; font-size: 13px; }");
        html.append(".params-box { background-color: #ffffff; border: 1px solid #dee2e6; border-radius: 6px; padding: 18px; margin-top: 15px; }");
        html.append(".params-box pre { margin: 0; font-family: 'Courier New', monospace; font-size: 13px; color: #495057; background-color: #f8f9fa; padding: 12px; border-radius: 4px; }");
        html.append("@media only screen and (max-width: 600px) { .info-grid { grid-template-columns: 1fr; } .content { padding: 20px; } .header { padding: 30px 20px; } }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>🚨 Test Failure Alert</h1>");
        html.append("<p>VentraFlow Test Automation Framework - Automated Notification</p>");
        html.append("</div>");
        
        html.append("<div class='content'>");
        
        // Test Information Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>📋 Test Information</div>");
        html.append("<div class='info-grid'>");
        html.append(createInfoItem("Test Class", "<code>" + NotificationFormatter.escapeHtml(info.getClassName()) + "</code>"));
        html.append(createInfoItem("Test Method", "<code>" + NotificationFormatter.escapeHtml(info.getTestName()) + "</code>"));
        if (info.getTestDescription() != null && !info.getTestDescription().isEmpty() && !info.getTestDescription().equals("Fail test check")) {
            html.append(createInfoItem("Description", NotificationFormatter.escapeHtml(info.getTestDescription())));
        }
        html.append(createInfoItem("Status", "<span class='badge badge-failure'>" + NotificationFormatter.escapeHtml(info.getStatus()) + "</span>"));
        html.append(createInfoItem("Execution Time", NotificationFormatter.formatExecutionTime(info.getExecutionTime())));
        html.append(createInfoItem("Timestamp", "<strong>" + NotificationFormatter.escapeHtml(NotificationFormatter.formatTimestamp(info.getTimestamp())) + "</strong>"));
        html.append("</div>");
        html.append("</div>");
        
        // Test Parameters (if available)
        if (info.getTestParameters() != null && !info.getTestParameters().isEmpty()) {
            html.append("<div class='section'>");
            html.append("<div class='section-title'>🔧 Test Parameters</div>");
            html.append("<div class='params-box'>");
            html.append("<pre>").append(NotificationFormatter.escapeHtml(info.getTestParameters())).append("</pre>");
            html.append("</div>");
            html.append("</div>");
        }
        
        // Error Information Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>❌ Error Information</div>");
        
        if (info.getExceptionType() != null && !info.getExceptionType().isEmpty()) {
            html.append("<div class='info-grid' style='margin-bottom: 20px;'>");
            html.append(createInfoItem("Exception Type", "<code style='color: #dc3545; font-weight: 600;'>" + NotificationFormatter.escapeHtml(info.getExceptionType()) + "</code>"));
            html.append("</div>");
        }
        
        // Format error message professionally using NotificationFormatter
        String formattedErrorMessage = NotificationFormatter.formatErrorMessage(info.getErrorMessage());
        html.append("<div class='error-box'>");
        html.append("<div class='error-header'>⚠️ Error Message</div>");
        html.append("<pre>").append(NotificationFormatter.escapeHtml(formattedErrorMessage)).append("</pre>");
        html.append("</div>");
        html.append("</div>");
        
        // Stack Trace Section
        if (info.getStackTrace() != null && !info.getStackTrace().isEmpty()) {
            html.append("<div class='section'>");
            html.append("<div class='section-title'>📜 Complete Stack Trace</div>");
            html.append("<div class='stacktrace'>");
            html.append("<pre>").append(NotificationFormatter.escapeHtml(info.getStackTrace())).append("</pre>");
            html.append("</div>");
            html.append("</div>");
        }
        
        // Environment Information Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>🌐 Environment Information</div>");
        html.append("<table>");
        html.append(createTableRow("Environment URL", NotificationFormatter.escapeHtml(info.getEnvironment())));
        html.append(createTableRow("Host Information", NotificationFormatter.escapeHtml(info.getHostName())));
        html.append(createTableRow("Java Version", NotificationFormatter.escapeHtml(info.getJavaVersion())));
        html.append(createTableRow("Operating System", NotificationFormatter.escapeHtml(info.getOsName())));
        html.append("</table>");
        html.append("</div>");
        
        html.append("</div>"); // content
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p><strong>VentraFlow Test Automation Framework</strong></p>");
        html.append("<p style='color: #868e96; margin-top: 10px;'>This is an automated notification generated when a test case fails during execution.</p>");
        html.append("<p style='color: #868e96; margin-top: 5px;'>Please investigate the test failure and take appropriate action.</p>");
        html.append("<p style='color: #adb5bd; font-size: 11px; margin-top: 15px; border-top: 1px solid #dee2e6; padding-top: 15px;'>Generated at: " + NotificationFormatter.escapeHtml(NotificationFormatter.formatTimestamp(info.getTimestamp())) + "</p>");
        html.append("</div>");
        
        html.append("</div>"); // container
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * Helper method to create info item
     */
    private static String createInfoItem(String label, String value) {
        return "<div class='info-item'>" +
               "<div class='info-label'>" + NotificationFormatter.escapeHtml(label) + "</div>" +
               "<div class='info-value'>" + value + "</div>" +
               "</div>";
    }

    /**
     * Helper method to create table row
     */
    private static String createTableRow(String label, String value) {
        return "<tr><td>" + NotificationFormatter.escapeHtml(label) + "</td><td>" + value + "</td></tr>";
    }

    /**
     * Send email notification when test suite execution completes with comprehensive summary
     * @param toEmail Recipient email address
     * @param summary Test suite execution summary
     */
    public static void sendTestSuiteSummaryEmail(String toEmail, TestSuiteSummary summary) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.ssl.trust", SMTP_HOST);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            
            // Subject based on status
            String statusEmoji = summary.getStatus().equals("PASSED") ? "✅" : 
                                summary.getStatus().equals("FAILED") ? "❌" : "⚠️";
            message.setSubject(statusEmoji + " Test Suite Execution Complete: " + summary.getSuiteName());
            
            String emailBody = buildSuiteSummaryEmailBody(summary);
            message.setContent(emailBody, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("✅ Test suite completion email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send suite summary email notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Build professional HTML email body for test suite execution summary
     */
    private static String buildSuiteSummaryEmailBody(TestSuiteSummary summary) {
        StringBuilder html = new StringBuilder();
        
        // Determine status styling
        String statusEmoji = summary.getStatus().equals("PASSED") ? "✅" : 
                            summary.getStatus().equals("FAILED") ? "❌" : "⚠️";
        String headerColor = summary.getStatus().equals("PASSED") ? 
                            "linear-gradient(135deg, #28a745 0%, #20c997 50%, #17a2b8 100%)" :
                            summary.getStatus().equals("FAILED") ?
                            "linear-gradient(135deg, #dc3545 0%, #c82333 50%, #bd2130 100%)" :
                            "linear-gradient(135deg, #ffc107 0%, #ff9800 50%, #f57c00 100%)";
        String badgeColor = summary.getStatus().equals("PASSED") ? "#28a745" : 
                           summary.getStatus().equals("FAILED") ? "#dc3545" : "#ffc107";
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<style>");
        html.append("* { margin: 0; padding: 0; box-sizing: border-box; }");
        html.append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; line-height: 1.6; color: #333333; background-color: #f4f4f4; margin: 0; padding: 20px; }");
        html.append(".container { max-width: 950px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.15); overflow: hidden; }");
        html.append(".header { background: ").append(headerColor).append("; color: white; padding: 40px 30px; text-align: center; }");
        html.append(".header h1 { margin: 0 0 10px 0; font-size: 28px; font-weight: 700; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }");
        html.append(".header p { margin: 0; opacity: 0.95; font-size: 15px; font-weight: 400; }");
        html.append(".content { padding: 35px 30px; }");
        html.append(".section { margin-bottom: 35px; background-color: #fafafa; border-radius: 8px; padding: 25px; border: 1px solid #e9ecef; }");
        html.append(".section:last-child { margin-bottom: 0; }");
        html.append(".section-title { font-size: 20px; font-weight: 700; color: #495057; margin-bottom: 20px; padding-bottom: 12px; border-bottom: 3px solid ").append(badgeColor).append("; display: flex; align-items: center; gap: 10px; }");
        html.append(".info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 18px; margin-top: 15px; }");
        html.append(".info-item { background: linear-gradient(to bottom, #ffffff 0%, #f8f9fa 100%); padding: 18px; border-radius: 6px; border-left: 4px solid ").append(badgeColor).append("; box-shadow: 0 2px 4px rgba(0,0,0,0.05); transition: transform 0.2s; }");
        html.append(".info-item:hover { transform: translateY(-2px); box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
        html.append(".info-label { font-weight: 700; color: #6c757d; font-size: 11px; text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 8px; }");
        html.append(".info-value { color: #212529; font-size: 18px; font-weight: 600; word-break: break-word; line-height: 1.5; }");
        html.append(".info-value code { background-color: #f8f9fa; padding: 5px 10px; border-radius: 4px; font-family: 'Courier New', monospace; font-size: 14px; border: 1px solid #dee2e6; }");
        html.append(".stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; margin: 20px 0; }");
        html.append(".stat-card { background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%); padding: 25px; border-radius: 8px; text-align: center; border: 2px solid #e9ecef; }");
        html.append(".stat-card.passed { border-color: #28a745; }");
        html.append(".stat-card.failed { border-color: #dc3545; }");
        html.append(".stat-card.skipped { border-color: #ffc107; }");
        html.append(".stat-card.total { border-color: #17a2b8; }");
        html.append(".stat-value { font-size: 32px; font-weight: 700; margin-bottom: 8px; }");
        html.append(".stat-label { font-size: 12px; text-transform: uppercase; color: #6c757d; font-weight: 600; letter-spacing: 0.5px; }");
        html.append(".stat-value.passed { color: #28a745; }");
        html.append(".stat-value.failed { color: #dc3545; }");
        html.append(".stat-value.skipped { color: #ffc107; }");
        html.append(".stat-value.total { color: #17a2b8; }");
        html.append(".progress-bar { width: 100%; height: 30px; background-color: #e9ecef; border-radius: 15px; overflow: hidden; margin: 20px 0; position: relative; }");
        html.append(".progress-fill { height: 100%; display: flex; align-items: center; justify-content: center; color: white; font-weight: 700; font-size: 12px; transition: width 0.3s ease; }");
        html.append(".progress-fill.passed { background: linear-gradient(90deg, #28a745 0%, #20c997 100%); }");
        html.append(".progress-fill.failed { background: linear-gradient(90deg, #dc3545 0%, #c82333 100%); }");
        html.append(".progress-fill.skipped { background: linear-gradient(90deg, #ffc107 0%, #ff9800 100%); }");
        html.append(".footer { background: linear-gradient(to bottom, #f8f9fa 0%, #e9ecef 100%); padding: 25px 30px; text-align: center; font-size: 13px; color: #6c757d; border-top: 2px solid #dee2e6; }");
        html.append(".footer p { margin: 8px 0; }");
        html.append(".footer strong { color: #495057; font-weight: 600; }");
        html.append(".badge { display: inline-block; padding: 8px 16px; border-radius: 20px; font-size: 14px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; }");
        html.append(".badge.passed { background: linear-gradient(135deg, #28a745 0%, #20c997 100%); color: white; box-shadow: 0 2px 4px rgba(40, 167, 69, 0.3); }");
        html.append(".badge.failed { background: linear-gradient(135deg, #dc3545 0%, #c82333 100%); color: white; box-shadow: 0 2px 4px rgba(220, 53, 69, 0.3); }");
        html.append(".badge.skipped { background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%); color: #212529; box-shadow: 0 2px 4px rgba(255, 193, 7, 0.3); }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 20px 0; background-color: #ffffff; border-radius: 6px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }");
        html.append("table tr:nth-child(even) { background-color: #f8f9fa; }");
        html.append("table tr:hover { background-color: #e9ecef; }");
        html.append("table td { padding: 14px 18px; border-bottom: 1px solid #dee2e6; }");
        html.append("table tr:last-child td { border-bottom: none; }");
        html.append("table td:first-child { font-weight: 700; color: #495057; width: 220px; background-color: #f8f9fa; }");
        html.append("table td:last-child { color: #212529; font-family: 'Courier New', monospace; font-size: 13px; }");
        html.append("@media only screen and (max-width: 600px) { .stats-grid { grid-template-columns: repeat(2, 1fr); } .info-grid { grid-template-columns: 1fr; } .content { padding: 20px; } .header { padding: 30px 20px; } }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>").append(statusEmoji).append(" Test Suite Execution Complete</h1>");
        html.append("<p>VentraFlow Test Automation Framework - Execution Summary Report</p>");
        html.append("</div>");
        
        html.append("<div class='content'>");
        
        // Suite Information Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>📋 Suite Information</div>");
        html.append("<div class='info-grid'>");
        html.append(createInfoItem("Suite Name", "<code>" + NotificationFormatter.escapeHtml(summary.getSuiteName()) + "</code>"));
        html.append(createInfoItem("Overall Status", "<span class='badge " + summary.getStatus().toLowerCase() + "'>" + statusEmoji + " " + NotificationFormatter.escapeHtml(summary.getStatus()) + "</span>"));
        html.append(createInfoItem("Total Duration", NotificationFormatter.formatExecutionTime(summary.getTotalDuration())));
        html.append(createInfoItem("Pass Percentage", String.format("<strong>%.2f%%</strong>", summary.getPassPercentage())));
        html.append("</div>");
        html.append("</div>");
        
        // Test Results Statistics Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>📊 Test Execution Statistics</div>");
        html.append("<div class='stats-grid'>");
        html.append("<div class='stat-card passed'>");
        html.append("<div class='stat-value passed'>").append(summary.getPassedTests()).append("</div>");
        html.append("<div class='stat-label'>✅ Passed</div>");
        html.append("</div>");
        html.append("<div class='stat-card failed'>");
        html.append("<div class='stat-value failed'>").append(summary.getFailedTests()).append("</div>");
        html.append("<div class='stat-label'>❌ Failed</div>");
        html.append("</div>");
        html.append("<div class='stat-card skipped'>");
        html.append("<div class='stat-value skipped'>").append(summary.getSkippedTests()).append("</div>");
        html.append("<div class='stat-label'>⏭️  Skipped</div>");
        html.append("</div>");
        html.append("<div class='stat-card total'>");
        html.append("<div class='stat-value total'>").append(summary.getTotalTests()).append("</div>");
        html.append("<div class='stat-label'>📊 Total Tests</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Progress Bar Visualization
        if (summary.getTotalTests() > 0) {
            html.append("<div style='margin-top: 25px;'>");
            html.append("<div style='margin-bottom: 10px; font-weight: 600; color: #495057;'>Test Execution Progress</div>");
            
            int passedPercent = (int) ((summary.getPassedTests() * 100.0) / summary.getTotalTests());
            int failedPercent = (int) ((summary.getFailedTests() * 100.0) / summary.getTotalTests());
            int skippedPercent = (int) ((summary.getSkippedTests() * 100.0) / summary.getTotalTests());
            
            html.append("<div class='progress-bar'>");
            if (passedPercent > 0) {
                html.append("<div class='progress-fill passed' style='width: ").append(passedPercent).append("%;'>")
                    .append(passedPercent > 5 ? passedPercent + "%" : "").append("</div>");
            }
            if (failedPercent > 0) {
                html.append("<div class='progress-fill failed' style='width: ").append(failedPercent).append("%;'>")
                    .append(failedPercent > 5 ? failedPercent + "%" : "").append("</div>");
            }
            if (skippedPercent > 0) {
                html.append("<div class='progress-fill skipped' style='width: ").append(skippedPercent).append("%;'>")
                    .append(skippedPercent > 5 ? skippedPercent + "%" : "").append("</div>");
            }
            html.append("</div>");
            html.append("</div>");
        }
        html.append("</div>");
        
        // Environment Information Section
        html.append("<div class='section'>");
        html.append("<div class='section-title'>🌐 Environment Information</div>");
        html.append("<table>");
        html.append(createTableRow("Environment URL", NotificationFormatter.escapeHtml(summary.getEnvironment())));
        html.append(createTableRow("Host Information", NotificationFormatter.escapeHtml(summary.getHostName())));
        html.append(createTableRow("Java Version", NotificationFormatter.escapeHtml(summary.getJavaVersion())));
        html.append(createTableRow("Operating System", NotificationFormatter.escapeHtml(summary.getOsName())));
        html.append("</table>");
        html.append("</div>");
        
        html.append("</div>"); // content
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p><strong>VentraFlow Test Automation Framework</strong></p>");
        html.append("<p style='color: #868e96; margin-top: 10px;'>This is an automated test suite execution summary report.</p>");
        if (summary.getFailedTests() > 0) {
            html.append("<p style='color: #dc3545; margin-top: 5px; font-weight: 600;'>⚠️ Please review failed tests and take appropriate action.</p>");
        } else {
            html.append("<p style='color: #28a745; margin-top: 5px; font-weight: 600;'>✅ All tests executed successfully!</p>");
        }
        html.append("<p style='color: #adb5bd; font-size: 11px; margin-top: 15px; border-top: 1px solid #dee2e6; padding-top: 15px;'>Generated at: " + NotificationFormatter.escapeHtml(NotificationFormatter.formatTimestamp(summary.getTimestamp())) + "</p>");
        html.append("</div>");
        
        html.append("</div>"); // container
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }
}
