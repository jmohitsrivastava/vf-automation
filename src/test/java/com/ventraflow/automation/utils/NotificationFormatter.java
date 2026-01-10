package com.ventraflow.automation.utils;

import com.ventraflow.automation.listeners.TestFailureListener.TestFailureInfo;

/**
 * Utility class for formatting notification messages
 * Provides consistent formatting for Slack and Email notifications
 */
public class NotificationFormatter {

    /**
     * Format execution time in human-readable format
     */
    public static String formatExecutionTime(long milliseconds) {
        if (milliseconds < 1000) {
            return milliseconds + " ms";
        } else if (milliseconds < 60000) {
            return String.format("%.2f seconds", milliseconds / 1000.0);
        } else {
            long minutes = milliseconds / 60000;
            long seconds = (milliseconds % 60000) / 1000;
            return minutes + " min " + seconds + " sec (" + milliseconds + " ms)";
        }
    }

    /**
     * Format timestamp in readable format
     */
    public static String formatTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return "N/A";
        }
        return timestamp;
    }

    /**
     * Truncate text with ellipsis if too long
     */
    public static String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "... (truncated)";
    }

    /**
     * Format stack trace - get first N lines
     */
    public static String formatStackTrace(String stackTrace, int maxLines) {
        if (stackTrace == null || stackTrace.isEmpty()) {
            return "No stack trace available.";
        }
        
        String[] lines = stackTrace.split("\n");
        StringBuilder formatted = new StringBuilder();
        int linesToShow = Math.min(maxLines, lines.length);
        
        for (int i = 0; i < linesToShow; i++) {
            formatted.append(lines[i]).append("\n");
        }
        
        if (lines.length > maxLines) {
            formatted.append("\n... (").append(lines.length - maxLines).append(" more lines)");
            formatted.append("\n\nFor complete stack trace, please check the email notification or test logs.");
        }
        
        return formatted.toString();
    }

    /**
     * Escape HTML special characters
     */
    public static String escapeHtml(String text) {
        if (text == null || text.trim().isEmpty()) return "N/A";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    /**
     * Escape Slack markdown special characters
     */
    public static String escapeSlackMarkdown(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }

    /**
     * Format error message for professional display
     */
    public static String formatErrorMessage(String errorMessage) {
        if (errorMessage == null || errorMessage.isEmpty()) {
            return "No detailed error message available. Please check the stack trace for more information.";
        }
        
        // If message already has professional formatting, return as-is
        if (errorMessage.contains("━━━━") || errorMessage.contains("════") || errorMessage.contains("TEST")) {
            return errorMessage;
        }
        
        // Otherwise, format it professionally
        StringBuilder formatted = new StringBuilder();
        formatted.append("TEST ASSERTION FAILURE\n");
        formatted.append("═══════════════════════════════════════════════════════════\n");
        formatted.append(errorMessage);
        formatted.append("\n═══════════════════════════════════════════════════════════\n");
        formatted.append("IMPACT: This test failure indicates a validation issue that requires investigation.\n");
        formatted.append("ACTION REQUIRED: Review the assertion details and verify the expected vs actual values.");
        
        return formatted.toString();
    }

    /**
     * Get priority/severity emoji based on exception type
     */
    public static String getSeverityEmoji(String exceptionType) {
        if (exceptionType == null) return "⚠️";
        
        String type = exceptionType.toLowerCase();
        if (type.contains("assertion") || type.contains("fail")) {
            return "❌";
        } else if (type.contains("null") || type.contains("pointer")) {
            return "🔥";
        } else if (type.contains("timeout") || type.contains("connection")) {
            return "⏱️";
        } else {
            return "⚠️";
        }
    }

    /**
     * Format test name for display
     */
    public static String formatTestName(String fullTestName) {
        if (fullTestName == null || fullTestName.isEmpty()) {
            return "Unknown Test";
        }
        
        // Extract class and method names
        int lastDot = fullTestName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fullTestName.length() - 1) {
            String className = fullTestName.substring(0, lastDot);
            String methodName = fullTestName.substring(lastDot + 1);
            
            // Extract simple class name
            int lastSlash = className.lastIndexOf('.');
            String simpleClassName = lastSlash >= 0 ? className.substring(lastSlash + 1) : className;
            
            return simpleClassName + "." + methodName;
        }
        
        return fullTestName;
    }

    /**
     * Create a formatted summary of test failure for quick review
     */
    public static String createFailureSummary(TestFailureInfo info) {
        StringBuilder summary = new StringBuilder();
        summary.append("📋 QUICK SUMMARY\n");
        summary.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        summary.append("Test: ").append(formatTestName(info.getFullTestName())).append("\n");
        summary.append("Status: ").append(info.getStatus()).append("\n");
        summary.append("Exception: ").append(info.getExceptionType() != null ? info.getExceptionType() : "N/A").append("\n");
        summary.append("Duration: ").append(formatExecutionTime(info.getExecutionTime())).append("\n");
        summary.append("Time: ").append(formatTimestamp(info.getTimestamp())).append("\n");
        summary.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        return summary.toString();
    }
}
