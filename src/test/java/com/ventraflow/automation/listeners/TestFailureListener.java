package com.ventraflow.automation.listeners;

import com.ventraflow.automation.utils.ConfigReader;
import com.ventraflow.automation.utils.EmailUtil;
import com.ventraflow.automation.utils.NotificationFormatter;
import com.ventraflow.automation.utils.SlackUtil;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestFailureListener implements ITestListener {

    private static final String NOTIFICATION_EMAIL = "srivastavam971@gmail.com";

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("🔔 [TestFailureListener] onTestFailure() called!");
        
        // Collect comprehensive test failure information
        TestFailureInfo failureInfo = collectTestFailureInfo(result);
        
        System.out.println("🔔 [TestFailureListener] Test failed: " + failureInfo.getFullTestName());
        System.out.println("🔔 [TestFailureListener] Error: " + failureInfo.getErrorMessage());

        // Send Slack notification with comprehensive details
        try {
            System.out.println(" slack [TestFailureListener] Attempting to send Slack notification...");
            SlackUtil.sendTestFailureMessage(failureInfo);
        } catch (Exception e) {
            System.err.println("❌ [TestFailureListener] Failed to send Slack notification: " + e.getMessage());
            e.printStackTrace();
        }

        // Send Email notification with comprehensive details
        try {
            System.out.println("📧 [TestFailureListener] Attempting to send email to: " + NOTIFICATION_EMAIL);
            EmailUtil.sendTestFailureEmail(NOTIFICATION_EMAIL, failureInfo);
            System.out.println("🔔 [TestFailureListener] Email send call completed");
        } catch (Exception e) {
            System.err.println("❌ [TestFailureListener] Failed to send email notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Collect comprehensive information about test failure
     */
    private TestFailureInfo collectTestFailureInfo(ITestResult result) {
        TestFailureInfo info = new TestFailureInfo();
        
        // Basic test information
        info.setTestName(result.getMethod().getMethodName());
        info.setClassName(result.getTestClass().getName());
        info.setFullTestName(result.getTestClass().getName() + "." + result.getMethod().getMethodName());
        info.setTestDescription(result.getMethod().getDescription());
        
        // Test execution information
        info.setExecutionTime(result.getEndMillis() - result.getStartMillis());
        info.setStatus(getStatusString(result.getStatus()));
        
        // Test parameters
        Object[] parameters = result.getParameters();
        if (parameters != null && parameters.length > 0) {
            StringBuilder params = new StringBuilder();
            for (int i = 0; i < parameters.length; i++) {
                if (i > 0) params.append(", ");
                params.append(parameters[i] != null ? parameters[i].toString() : "null");
            }
            info.setTestParameters(params.toString());
        }
        
        // Error information - comprehensive error capture
        Throwable throwable = result.getThrowable();
        if (throwable != null) {
            // Get exception type
            String exceptionType = throwable.getClass().getSimpleName();
            if (exceptionType == null || exceptionType.isEmpty()) {
                exceptionType = throwable.getClass().getName();
            }
            info.setExceptionType(exceptionType);
            
            // Get detailed error message with professional formatting using NotificationFormatter
            StringBuilder errorMsg = new StringBuilder();
            String simpleMessage = throwable.getMessage();
            
            if (simpleMessage != null && !simpleMessage.isEmpty()) {
                // Use NotificationFormatter to format error message professionally
                errorMsg.append(NotificationFormatter.formatErrorMessage(simpleMessage));
            } else {
                errorMsg.append("TEST EXECUTION FAILURE\n");
                errorMsg.append("═══════════════════════════════════════════════════════════\n");
                errorMsg.append("Exception Type: ").append(throwable.getClass().getSimpleName());
                errorMsg.append("\n\nNo detailed error message available.");
                errorMsg.append("\nPlease refer to the complete stack trace below for debugging information.");
                errorMsg.append("\n═══════════════════════════════════════════════════════════\n");
            }
            
            // Add cause information if available
            Throwable cause = throwable.getCause();
            if (cause != null) {
                errorMsg.append("\n\nROOT CAUSE ANALYSIS\n");
                errorMsg.append("─────────────────────────────────────────────────────────────\n");
                errorMsg.append("Root Exception: ").append(cause.getClass().getSimpleName());
                if (cause.getMessage() != null && !cause.getMessage().isEmpty()) {
                    errorMsg.append("\nRoot Cause Message: ").append(cause.getMessage());
                }
                errorMsg.append("\n─────────────────────────────────────────────────────────────\n");
            }
            
            errorMsg.append("\nRECOMMENDED ACTIONS:\n");
            errorMsg.append("1. Review the test case logic and expected behavior\n");
            errorMsg.append("2. Verify test data and environment configuration\n");
            errorMsg.append("3. Check the complete stack trace for detailed error location\n");
            errorMsg.append("4. Validate API responses and data transformations if applicable\n");
            
            info.setErrorMessage(errorMsg.toString());
            
            // Full stack trace
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            info.setStackTrace(sw.toString());
        } else {
            info.setExceptionType("Unknown Exception");
            info.setErrorMessage("Test failed without exception details. Please check test logs for more information.");
            info.setStackTrace("No stack trace available.");
        }
        
        // Environment information
        info.setEnvironment(ConfigReader.get("base.url", "N/A"));
        info.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        info.setHostName(System.getProperty("user.name") + "@" + getHostName());
        info.setJavaVersion(System.getProperty("java.version"));
        info.setOsName(System.getProperty("os.name") + " " + System.getProperty("os.version"));
        
        return info;
    }

    private String getStatusString(int status) {
        switch (status) {
            case ITestResult.SUCCESS: return "SUCCESS";
            case ITestResult.FAILURE: return "FAILURE";
            case ITestResult.SKIP: return "SKIP";
            case ITestResult.SUCCESS_PERCENTAGE_FAILURE: return "SUCCESS_PERCENTAGE_FAILURE";
            default: return "UNKNOWN";
        }
    }

    private String getHostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Unknown";
        }
    }

    /**
     * Data class to hold test failure information
     */
    public static class TestFailureInfo {
        private String testName;
        private String className;
        private String fullTestName;
        private String testDescription;
        private String errorMessage;
        private String exceptionType;
        private String stackTrace;
        private String testParameters;
        private long executionTime;
        private String status;
        private String environment;
        private String timestamp;
        private String hostName;
        private String javaVersion;
        private String osName;

        // Getters and Setters
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        
        public String getFullTestName() { return fullTestName; }
        public void setFullTestName(String fullTestName) { this.fullTestName = fullTestName; }
        
        public String getTestDescription() { return testDescription; }
        public void setTestDescription(String testDescription) { this.testDescription = testDescription; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public String getExceptionType() { return exceptionType; }
        public void setExceptionType(String exceptionType) { this.exceptionType = exceptionType; }
        
        public String getStackTrace() { return stackTrace; }
        public void setStackTrace(String stackTrace) { this.stackTrace = stackTrace; }
        
        public String getTestParameters() { return testParameters; }
        public void setTestParameters(String testParameters) { this.testParameters = testParameters; }
        
        public long getExecutionTime() { return executionTime; }
        public void setExecutionTime(long executionTime) { this.executionTime = executionTime; }
        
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
