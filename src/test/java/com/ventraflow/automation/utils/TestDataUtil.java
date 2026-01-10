package com.ventraflow.automation.utils;

import java.util.List;
import java.util.UUID;

/**
 * Utility class for generating test data
 * Provides reusable methods for creating test data across all test classes
 */
public class TestDataUtil {

    /**
     * Generate unique email address for testing
     * @param prefix Optional prefix (e.g., "partner", "user")
     * @return Unique email address
     */
    public static String generateUniqueEmail(String prefix) {
        String emailPrefix = (prefix != null && !prefix.isEmpty()) ? prefix : "test";
        return emailPrefix.toLowerCase() + "+" + UUID.randomUUID() + "@test.com";
    }

    /**
     * Generate unique email address with default prefix
     */
    public static String generateUniqueEmail() {
        return generateUniqueEmail("test");
    }

    /**
     * Generate unique name for testing
     * @param prefix Optional prefix (e.g., "Partner", "User")
     * @return Unique name
     */
    public static String generateUniqueName(String prefix) {
        String namePrefix = (prefix != null && !prefix.isEmpty()) ? prefix : "Test";
        return namePrefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Generate unique name with default prefix
     */
    public static String generateUniqueName() {
        return generateUniqueName("Test");
    }

    /**
     * Generate unique AS2 ID for partner testing
     */
    public static String generateUniqueAs2Id() {
        return "AS2-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    /**
     * Generate unique alias for testing
     */
    public static String generateUniqueAlias(String prefix) {
        String aliasPrefix = (prefix != null && !prefix.isEmpty()) ? prefix : "alias";
        return aliasPrefix.toLowerCase() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Generate unique alias with default prefix
     */
    public static String generateUniqueAlias() {
        return generateUniqueAlias("alias");
    }

    /**
     * Get default ISA qualifier for partner
     */
    public static String getDefaultIsaQualifier() {
        return "ZZ"; // Mutually defined
    }

    /**
     * Get default ISA identifier list
     */
    public static List<String> getDefaultIsaIdentifier() {
        return List.of(UUID.randomUUID().toString().substring(0, 9));
    }

    /**
     * Get default GS identifier list
     */
    public static List<String> getDefaultGsIdentifier() {
        return List.of(UUID.randomUUID().toString().substring(0, 9));
    }

    /**
     * Generate unique ID format (similar to MongoDB ObjectId format)
     */
    public static String generateMockObjectId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
