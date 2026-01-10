package com.ventraflow.automation.listeners;

import com.ventraflow.automation.utils.ConfigReader;
import com.ventraflow.automation.utils.EmailUtil;
import com.ventraflow.automation.utils.SlackUtil;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Listener to send notifications when test suite execution completes
 * Sends summary of all test results (passed, failed, skipped) to Slack and Email
 */
public class TestSuiteCompletionListener implements ISuiteListener {

    private static final String NOTIFICATION_EMAIL = "srivastavam971@gmail.com";
    
    // Thread-safe counters for test execution statistics
    private static final Map<String, AtomicInteger> suiteStats = new HashMap<>();
    
    @Override
    public void onStart(ISuite suite) {
        // Initialize counters when suite starts
        String suiteName = suite.getName();
        suiteStats.put(suiteName, new AtomicInteger(0)); // Will be used to track start time if needed
        System.out.println("🚀 [TestSuiteCompletionListener] Test suite started: " + suiteName);
    }

    @Override
    public void onFinish(ISuite suite) {
        System.out.println("🏁 [TestSuiteCompletionListener] Test suite completed: " + suite.getName());
        
        // Collect suite execution statistics
        TestSuiteSummary summary = collectSuiteSummary(suite);
        
        // Send notifications only if suite completed (not if all tests were skipped)
        if (summary.getTotalTests() > 0) {
            // Send Slack notification
            try {
                System.out.println("📊 [TestSuiteCompletionListener] Sending suite completion notification to Slack...");
                SlackUtil.sendTestSuiteSummary(summary);
            } catch (Exception e) {
                System.err.println("❌ [TestSuiteCompletionListener] Failed to send Slack notification: " + e.getMessage());
                e.printStackTrace();
            }

            // Send Email notification
            try {
                System.out.println("📧 [TestSuiteCompletionListener] Sending suite completion notification to Email...");
                EmailUtil.sendTestSuiteSummaryEmail(NOTIFICATION_EMAIL, summary);
            } catch (Exception e) {
                System.err.println("❌ [TestSuiteCompletionListener] Failed to send Email notification: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Collect comprehensive test suite execution summary
     */
    private TestSuiteSummary collectSuiteSummary(ISuite suite) {
        TestSuiteSummary summary = new TestSuiteSummary();
        
        summary.setSuiteName(suite.getName());
        
        // Get all test results from suite
        Map<String, ISuiteResult> suiteResults = suite.getResults();
        int totalTests = 0;
        int passedTests = 0;
        int failedTests = 0;
        int skippedTests = 0;
        long totalDuration = 0;
        
        for (ISuiteResult suiteResult : suiteResults.values()) {
            ITestContext context = suiteResult.getTestContext();
            totalTests += context.getAllTestMethods().length;
            passedTests += context.getPassedTests().size();
            failedTests += context.getFailedTests().size();
            skippedTests += context.getSkippedTests().size();
            
            // Calculate duration
            long startTime = context.getStartDate().getTime();
            long endTime = context.getEndDate().getTime();
            totalDuration += (endTime - startTime);
        }
        
        summary.setTotalTests(totalTests);
        summary.setPassedTests(passedTests);
        summary.setFailedTests(failedTests);
        summary.setSkippedTests(skippedTests);
        summary.setTotalDuration(totalDuration);
        
        // Calculate pass percentage
        double passPercentage = totalTests > 0 ? (double) passedTests / totalTests * 100 : 0;
        summary.setPassPercentage(passPercentage);
        
        // Determine suite status
        String status = failedTests > 0 ? "FAILED" : (skippedTests == totalTests ? "SKIPPED" : "PASSED");
        summary.setStatus(status);
        
        // Environment information
        summary.setEnvironment(ConfigReader.get("base.url", "N/A"));
        summary.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        summary.setHostName(System.getProperty("user.name") + "@" + getHostName());
        summary.setJavaVersion(System.getProperty("java.version"));
        summary.setOsName(System.getProperty("os.name") + " " + System.getProperty("os.version"));
        
        return summary;
    }

    private String getHostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Unknown";
        }
    }

    /**
     * Data class to hold test suite execution summary
     */
    public static class TestSuiteSummary {
        private String suiteName;
        private int totalTests;
        private int passedTests;
        private int failedTests;
        private int skippedTests;
        private long totalDuration;
        private double passPercentage;
        private String status;
        private String environment;
        private String timestamp;
        private String hostName;
        private String javaVersion;
        private String osName;

        // Getters and Setters
        public String getSuiteName() { return suiteName; }
        public void setSuiteName(String suiteName) { this.suiteName = suiteName; }
        
        public int getTotalTests() { return totalTests; }
        public void setTotalTests(int totalTests) { this.totalTests = totalTests; }
        
        public int getPassedTests() { return passedTests; }
        public void setPassedTests(int passedTests) { this.passedTests = passedTests; }
        
        public int getFailedTests() { return failedTests; }
        public void setFailedTests(int failedTests) { this.failedTests = failedTests; }
        
        public int getSkippedTests() { return skippedTests; }
        public void setSkippedTests(int skippedTests) { this.skippedTests = skippedTests; }
        
        public long getTotalDuration() { return totalDuration; }
        public void setTotalDuration(long totalDuration) { this.totalDuration = totalDuration; }
        
        public double getPassPercentage() { return passPercentage; }
        public void setPassPercentage(double passPercentage) { this.passPercentage = passPercentage; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getEnvironment() { return environment; }
        public void setEnvironment(String environment) { this.environment = environment; }
        
        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
        
        public String getHostName() { return hostName; }
        public void setHostName(String hostName) { this.hostName = hostName; }
        
        public String getJavaVersion() { return javaVersion; }
        public void setJavaVersion(String javaVersion) { this.javaVersion = javaVersion; }
        
        public String getOsName() { return osName; }
        public void setOsName(String osName) { this.osName = osName; }
    }
}
