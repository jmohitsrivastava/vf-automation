# 📧 Email Notification Setup Guide

## Overview
Test failure notifications are automatically sent to `srivastavam971@gmail.com` when any test case fails.

## Setup Instructions

### Step 1: Generate Gmail App Password

1. Go to your Google Account: https://myaccount.google.com/
2. Navigate to **Security** → **2-Step Verification** (must be enabled)
3. Scroll down to **App passwords**
4. Click **Select app** → Choose **Mail**
5. Click **Select device** → Choose **Other (Custom name)**
6. Enter name: `Test Automation`
7. Click **Generate**
8. Copy the 16-character password (e.g., `abcd efgh ijkl mnop`)

### Step 2: Update config.properties

Open `src/test/resources/config.properties` and update:

```properties
email.password=your-16-character-app-password
```

**Example:**
```properties
email.password=abcd efgh ijkl mnop
```

**Note:** Remove spaces if any, or keep them - both work.

### Step 3: Verify Setup

Run a test that you know will fail to verify email notification:

```bash
mvn test -Dtest=CreateUserTests#createUserWithoutToken
```

## How It Works

1. **TestFailureListener** automatically listens to all test failures
2. When a test fails, it captures:
   - Test name (class + method)
   - Error message
   - Timestamp
3. **EmailUtil** sends an HTML email to `srivastavam971@gmail.com`
4. Email includes:
   - Test name
   - Error details
   - Timestamp

## Email Configuration

- **SMTP Host:** smtp.gmail.com
- **SMTP Port:** 587
- **From Email:** srivastavam971@gmail.com
- **To Email:** srivastavam971@gmail.com (configured in TestFailureListener)

## Troubleshooting

### Email not sending?

1. **Check App Password:** Make sure you're using App Password, not regular password
2. **Check 2-Step Verification:** Must be enabled to generate App Passwords
3. **Check config.properties:** Verify `email.password` is set correctly
4. **Check Console:** Look for error messages in test output

### Common Errors

- **Authentication failed:** Wrong App Password or 2-Step Verification not enabled
- **Connection timeout:** Check internet connection or firewall settings
- **Email not received:** Check spam folder

## Files Modified

- `pom.xml` - Added JavaMail dependency
- `src/test/java/com/ventraflow/automation/utils/EmailUtil.java` - Email sending utility
- `src/test/java/com/ventraflow/automation/listeners/TestFailureListener.java` - Test failure listener
- `src/test/resources/RegressionTesting.xml` - Added listener
- `src/test/resources/testng-certificate.xml` - Added listener
- `src/test/resources/testng-partner.xml` - Added listener
- `src/test/resources/config.properties` - Added email.password property

## Testing Email Notification

To test if email notification works:

1. Temporarily modify a test to force failure
2. Run the test
3. Check email inbox for notification

Example test modification:
```java
@Test
public void testEmailNotification() {
    Assert.fail("Testing email notification");
}
```
