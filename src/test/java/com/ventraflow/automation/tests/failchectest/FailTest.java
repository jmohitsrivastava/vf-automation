package com.ventraflow.automation.tests.failchectest;

import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Fail Test Class - For testing notification system
 * This test intentionally fails to verify Slack and Email notification functionality
 */
@Epic("Notification System")
@Feature("Test Failure Notification")
public class FailTest {

    @BeforeMethod
    public void setup() {
        // Setup method if needed in future
    }

    /**
     * Test method to verify notification system
     * This test intentionally fails to trigger Slack and Email notifications
     */
    @Test(description = "Test notification system - Simulating realistic test failure scenario")
    @Severity(SeverityLevel.NORMAL)
    @Story("Notification system should send alerts when test fails")
    public void failTestCheck() {
        // Simulating a realistic test failure scenario for notification testing
        String expectedStatus = "active";
        String actualStatus = "inactive";
        String testResourceId = "test-resource-12345";
        
        // Realistic assertion failure message format
        Assert.assertEquals(actualStatus, expectedStatus, 
            String.format(
                "TEST ASSERTION FAILED: Resource status mismatch\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Resource ID: %s\n" +
                "Expected Status: %s\n" +
                "Actual Status: %s\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "This indicates the resource is not in the expected state. " +
                "Please verify the resource configuration and retry the operation.",
                testResourceId, expectedStatus, actualStatus
            )
        );
    }
}
