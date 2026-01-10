package com.ventraflow.automation.utils;

import com.ventraflow.automation.listeners.TestFailureListener.TestFailureInfo;
import com.ventraflow.automation.listeners.TestSuiteCompletionListener.TestSuiteSummary;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Utility class for sending Slack notifications
 * Provides professional, well-formatted Slack messages for test failures
 */
public class SlackUtil {

    // Get Slack webhook URL from config.properties
    // Add to config.properties as: slack.webhook.url=https://hooks.slack.com/services/YOUR/WEBHOOK/URL
    private static final String SLACK_WEBHOOK_URL = ConfigReader.get("slack.webhook.url", "");

    /**
     * Send Slack notification when test fails with comprehensive details
     * @param failureInfo Complete test failure information
     */
    public static void sendTestFailureMessage(TestFailureInfo failureInfo) {
        // Skip if webhook URL is not configured
        if (SLACK_WEBHOOK_URL == null || SLACK_WEBHOOK_URL.isEmpty() || SLACK_WEBHOOK_URL.equals("")) {
            System.out.println("⚠️  Slack webhook URL not configured. Skipping Slack notification.");
            System.out.println("💡 Add 'slack.webhook.url' to config.properties to enable Slack notifications.");
            return;
        }

        try {
            // Build Slack message payload with professional formatting
            Map<String, Object> slackMessage = buildSlackMessage(failureInfo);

            // Send POST request to Slack webhook
            int statusCode = given()
                    .relaxedHTTPSValidation()
                    .contentType("application/json")
                    .body(slackMessage)
                    .when()
                    .post(SLACK_WEBHOOK_URL)
                    .then()
                    .extract()
                    .statusCode();

            if (statusCode == 200) {
                System.out.println("✅ Test failure notification sent to Slack successfully!");
            } else {
                System.err.println("⚠️  Slack webhook returned status code: " + statusCode);
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to send Slack notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Build Slack message in Block Kit format with comprehensive test failure details
     * Uses professional formatting standards
     */
    private static Map<String, Object> buildSlackMessage(TestFailureInfo info) {
        Map<String, Object> message = new HashMap<>();
        
        // Main text (fallback for older Slack clients)
        String testName = NotificationFormatter.formatTestName(info.getFullTestName());
        String severityEmoji = NotificationFormatter.getSeverityEmoji(info.getExceptionType());
        message.put("text", severityEmoji + " Test Failure Alert: " + testName);

        // Block Kit format for rich formatting
        java.util.List<Map<String, Object>> blocks = new java.util.ArrayList<>();

        // Header block with severity indicator
        Map<String, Object> headerBlock = new HashMap<>();
        headerBlock.put("type", "header");
        Map<String, Object> headerText = new HashMap<>();
        headerText.put("type", "plain_text");
        headerText.put("text", severityEmoji + " Test Failure Alert - VentraFlow Automation");
        headerBlock.put("text", headerText);
        blocks.add(headerBlock);

        // Divider
        blocks.add(createDivider());

        // Quick Summary Section (using NotificationFormatter)
        Map<String, Object> summarySection = new HashMap<>();
        summarySection.put("type", "section");
        Map<String, Object> summaryText = new HashMap<>();
        summaryText.put("type", "mrkdwn");
        summaryText.put("text", "*📋 Quick Summary*\n```" + 
            NotificationFormatter.escapeSlackMarkdown(
                NotificationFormatter.createFailureSummary(info)
            ) + "```");
        summarySection.put("text", summaryText);
        blocks.add(summarySection);

        blocks.add(createDivider());

        // Test Information Section
        Map<String, Object> testInfoSection = new HashMap<>();
        testInfoSection.put("type", "section");
        java.util.List<Map<String, Object>> testFields = new java.util.ArrayList<>();
        
        testFields.add(createField("*Test Class:*", "`" + NotificationFormatter.escapeSlackMarkdown(info.getClassName()) + "`"));
        testFields.add(createField("*Test Method:*", "`" + NotificationFormatter.escapeSlackMarkdown(info.getTestName()) + "`"));
        
        if (info.getTestDescription() != null && !info.getTestDescription().isEmpty() && 
            !info.getTestDescription().equals("Fail test check")) {
            testFields.add(createField("*Description:*", NotificationFormatter.escapeSlackMarkdown(info.getTestDescription())));
        }
        
        testInfoSection.put("fields", testFields);
        blocks.add(testInfoSection);

        blocks.add(createDivider());

        // Error Information Section
        Map<String, Object> errorInfoSection = new HashMap<>();
        errorInfoSection.put("type", "section");
        java.util.List<Map<String, Object>> errorFields = new java.util.ArrayList<>();
        
        if (info.getExceptionType() != null && !info.getExceptionType().isEmpty()) {
            errorFields.add(createField("*Exception Type:*", "`" + NotificationFormatter.escapeSlackMarkdown(info.getExceptionType()) + "`"));
        }
        errorFields.add(createField("*Status:*", "`" + info.getStatus() + "`"));
        errorFields.add(createField("*Execution Time:*", NotificationFormatter.formatExecutionTime(info.getExecutionTime())));
        
        errorInfoSection.put("fields", errorFields);
        blocks.add(errorInfoSection);

        // Error Message Section - Professional Format
        String formattedErrorMessage = NotificationFormatter.formatErrorMessage(info.getErrorMessage());
        Map<String, Object> errorSection = new HashMap<>();
        errorSection.put("type", "section");
        Map<String, Object> errorText = new HashMap<>();
        errorText.put("type", "mrkdwn");
        
        // Truncate if too long (Slack has limits - 3000 chars per block)
        String errorMsg = NotificationFormatter.truncateText(formattedErrorMessage, 2000);
        
        errorText.put("text", "*⚠️ Error Message:*\n```" + NotificationFormatter.escapeSlackMarkdown(errorMsg) + "```");
        errorSection.put("text", errorText);
        blocks.add(errorSection);

        // Stack Trace Section (truncated for Slack - full in email)
        if (info.getStackTrace() != null && !info.getStackTrace().isEmpty()) {
            Map<String, Object> stackTraceSection = new HashMap<>();
            stackTraceSection.put("type", "section");
            Map<String, Object> stackTraceText = new HashMap<>();
            stackTraceText.put("type", "mrkdwn");
            
            // Format stack trace - first 25 lines for Slack
            String formattedStackTrace = NotificationFormatter.formatStackTrace(info.getStackTrace(), 25);
            stackTraceText.put("text", "*📜 Stack Trace (first 25 lines):*\n```" + 
                NotificationFormatter.escapeSlackMarkdown(formattedStackTrace) + "```");
            stackTraceSection.put("text", stackTraceText);
            blocks.add(stackTraceSection);
        }

        // Test Parameters Section (if available)
        if (info.getTestParameters() != null && !info.getTestParameters().isEmpty()) {
            Map<String, Object> paramsSection = new HashMap<>();
            paramsSection.put("type", "section");
            Map<String, Object> paramsText = new HashMap<>();
            paramsText.put("type", "mrkdwn");
            String params = NotificationFormatter.truncateText(info.getTestParameters(), 500);
            paramsText.put("text", "*🔧 Test Parameters:*\n`" + NotificationFormatter.escapeSlackMarkdown(params) + "`");
            paramsSection.put("text", paramsText);
            blocks.add(paramsSection);
        }

        blocks.add(createDivider());

        // Environment Information Section
        Map<String, Object> envSection = new HashMap<>();
        envSection.put("type", "section");
        java.util.List<Map<String, Object>> envFields = new java.util.ArrayList<>();
        
        envFields.add(createField("*Environment:*", NotificationFormatter.escapeSlackMarkdown(info.getEnvironment())));
        envFields.add(createField("*Host:*", NotificationFormatter.escapeSlackMarkdown(info.getHostName())));
        envFields.add(createField("*Java Version:*", NotificationFormatter.escapeSlackMarkdown(info.getJavaVersion())));
        envFields.add(createField("*Operating System:*", NotificationFormatter.escapeSlackMarkdown(info.getOsName())));
        
        envSection.put("fields", envFields);
        blocks.add(envSection);

        // Recommended Actions Section
        Map<String, Object> actionsSection = new HashMap<>();
        actionsSection.put("type", "section");
        Map<String, Object> actionsText = new HashMap<>();
        actionsText.put("type", "mrkdwn");
        actionsText.put("text", "*🔧 Recommended Actions:*\n" +
            "• Review test case logic and expected behavior\n" +
            "• Verify test data and environment configuration\n" +
            "• Check complete stack trace in email notification\n" +
            "• Validate API responses if applicable");
        actionsSection.put("text", actionsText);
        blocks.add(actionsSection);

        // Timestamp Footer
        Map<String, Object> timestampSection = new HashMap<>();
        timestampSection.put("type", "context");
        java.util.List<Map<String, Object>> timestampElements = new java.util.ArrayList<>();
        Map<String, Object> timestampElement = new HashMap<>();
        timestampElement.put("type", "mrkdwn");
        timestampElement.put("text", "⏰ " + NotificationFormatter.formatTimestamp(info.getTimestamp()) + 
            " | VentraFlow Test Automation Framework | For detailed information, check email notification");
        timestampElements.add(timestampElement);
        timestampSection.put("elements", timestampElements);
        blocks.add(timestampSection);

        message.put("blocks", blocks);

        return message;
    }

    /**
     * Helper method to create a field for Slack message
     */
    private static Map<String, Object> createField(String label, String value) {
        Map<String, Object> field = new HashMap<>();
        field.put("type", "mrkdwn");
        field.put("text", label + "\n" + value);
        return field;
    }

    /**
     * Helper method to create a divider
     */
    private static Map<String, Object> createDivider() {
        Map<String, Object> divider = new HashMap<>();
        divider.put("type", "divider");
        return divider;
    }

    /**
     * Send Slack notification when test suite execution completes with comprehensive summary
     * @param summary Test suite execution summary
     */
    public static void sendTestSuiteSummary(TestSuiteSummary summary) {
        // Skip if webhook URL is not configured
        if (SLACK_WEBHOOK_URL == null || SLACK_WEBHOOK_URL.isEmpty() || SLACK_WEBHOOK_URL.equals("")) {
            System.out.println("⚠️  Slack webhook URL not configured. Skipping Slack notification.");
            System.out.println("💡 Add 'slack.webhook.url' to config.properties to enable Slack notifications.");
            return;
        }

        try {
            // Build Slack message payload with professional formatting
            Map<String, Object> slackMessage = buildSuiteSummaryMessage(summary);

            // Send POST request to Slack webhook
            int statusCode = given()
                    .relaxedHTTPSValidation()
                    .contentType("application/json")
                    .body(slackMessage)
                    .when()
                    .post(SLACK_WEBHOOK_URL)
                    .then()
                    .extract()
                    .statusCode();

            if (statusCode == 200) {
                System.out.println("✅ Test suite completion notification sent to Slack successfully!");
            } else {
                System.err.println("⚠️  Slack webhook returned status code: " + statusCode);
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to send Slack suite summary notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Build Slack message in Block Kit format for test suite completion summary
     */
    private static Map<String, Object> buildSuiteSummaryMessage(TestSuiteSummary summary) {
        Map<String, Object> message = new HashMap<>();
        
        // Determine emoji and color based on status
        String statusEmoji = summary.getStatus().equals("PASSED") ? "✅" : 
                            summary.getStatus().equals("FAILED") ? "❌" : "⚠️";
        String statusColor = summary.getStatus().equals("PASSED") ? "#28a745" : 
                            summary.getStatus().equals("FAILED") ? "#dc3545" : "#ffc107";
        
        // Main text (fallback for older Slack clients)
        message.put("text", statusEmoji + " Test Suite Execution Complete: " + summary.getSuiteName());

        // Block Kit format for rich formatting
        java.util.List<Map<String, Object>> blocks = new java.util.ArrayList<>();

        // Header block
        Map<String, Object> headerBlock = new HashMap<>();
        headerBlock.put("type", "header");
        Map<String, Object> headerText = new HashMap<>();
        headerText.put("type", "plain_text");
        headerText.put("text", statusEmoji + " Test Suite Execution Complete - VentraFlow Automation");
        headerBlock.put("text", headerText);
        blocks.add(headerBlock);

        blocks.add(createDivider());

        // Suite Information Section
        Map<String, Object> suiteInfoSection = new HashMap<>();
        suiteInfoSection.put("type", "section");
        java.util.List<Map<String, Object>> suiteFields = new java.util.ArrayList<>();
        
        suiteFields.add(createField("*Suite Name:*", "`" + NotificationFormatter.escapeSlackMarkdown(summary.getSuiteName()) + "`"));
        suiteFields.add(createField("*Overall Status:*", "<" + statusColor + "|`" + summary.getStatus() + "`>"));
        suiteFields.add(createField("*Total Duration:*", NotificationFormatter.formatExecutionTime(summary.getTotalDuration())));
        suiteFields.add(createField("*Pass Percentage:*", String.format("%.2f%%", summary.getPassPercentage())));
        
        suiteInfoSection.put("fields", suiteFields);
        blocks.add(suiteInfoSection);

        blocks.add(createDivider());

        // Test Results Summary Section
        Map<String, Object> resultsSection = new HashMap<>();
        resultsSection.put("type", "section");
        java.util.List<Map<String, Object>> resultsFields = new java.util.ArrayList<>();
        
        resultsFields.add(createField("*✅ Passed:*", String.valueOf(summary.getPassedTests())));
        resultsFields.add(createField("*❌ Failed:*", String.valueOf(summary.getFailedTests())));
        resultsFields.add(createField("*⏭️  Skipped:*", String.valueOf(summary.getSkippedTests())));
        resultsFields.add(createField("*📊 Total Tests:*", String.valueOf(summary.getTotalTests())));
        
        resultsSection.put("fields", resultsFields);
        blocks.add(resultsSection);

        // Status indicator (visual bar)
        Map<String, Object> statusSection = new HashMap<>();
        statusSection.put("type", "section");
        Map<String, Object> statusText = new HashMap<>();
        statusText.put("type", "mrkdwn");
        
        StringBuilder statusBar = new StringBuilder();
        int passedBar = summary.getTotalTests() > 0 ? (summary.getPassedTests() * 20 / summary.getTotalTests()) : 0;
        int failedBar = summary.getTotalTests() > 0 ? (summary.getFailedTests() * 20 / summary.getTotalTests()) : 0;
        int skippedBar = summary.getTotalTests() > 0 ? (summary.getSkippedTests() * 20 / summary.getTotalTests()) : 0;
        
        statusBar.append("*Test Execution Status:*\n");
        statusBar.append("```\n");
        statusBar.append("✅ Passed: ").append("█".repeat(Math.max(0, passedBar))).append("\n");
        if (failedBar > 0) {
            statusBar.append("❌ Failed: ").append("█".repeat(failedBar)).append("\n");
        }
        if (skippedBar > 0) {
            statusBar.append("⏭️  Skipped: ").append("█".repeat(skippedBar)).append("\n");
        }
        statusBar.append("```");
        
        statusText.put("text", statusBar.toString());
        statusSection.put("text", statusText);
        blocks.add(statusSection);

        blocks.add(createDivider());

        // Environment Information Section
        Map<String, Object> envSection = new HashMap<>();
        envSection.put("type", "section");
        java.util.List<Map<String, Object>> envFields = new java.util.ArrayList<>();
        
        envFields.add(createField("*Environment URL:*", NotificationFormatter.escapeSlackMarkdown(summary.getEnvironment())));
        envFields.add(createField("*Host:*", NotificationFormatter.escapeSlackMarkdown(summary.getHostName())));
        envFields.add(createField("*Java Version:*", NotificationFormatter.escapeSlackMarkdown(summary.getJavaVersion())));
        envFields.add(createField("*Operating System:*", NotificationFormatter.escapeSlackMarkdown(summary.getOsName())));
        
        envSection.put("fields", envFields);
        blocks.add(envSection);

        // Timestamp Footer
        Map<String, Object> timestampSection = new HashMap<>();
        timestampSection.put("type", "context");
        java.util.List<Map<String, Object>> timestampElements = new java.util.ArrayList<>();
        Map<String, Object> timestampElement = new HashMap<>();
        timestampElement.put("type", "mrkdwn");
        timestampElement.put("text", "⏰ " + NotificationFormatter.formatTimestamp(summary.getTimestamp()) + 
            " | VentraFlow Test Automation Framework");
        timestampElements.add(timestampElement);
        timestampSection.put("elements", timestampElements);
        blocks.add(timestampSection);

        message.put("blocks", blocks);

        return message;
    }

}
