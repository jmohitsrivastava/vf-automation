package com.ventraflow.automation.models.usersmodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsersResponse {

    private List<User> results;
    private int page;
    private int limit;
    private int totalPages;
    private int totalResults;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class User {
        private String role;
        private boolean isEmailVerified;
        private boolean isActive;
        private boolean blocked;
        private String blockedReason;
        private String blockedBy;
        private boolean isTwoFAEnabled;
        private boolean isApproved;
        private String inviteStatus;
        private String name;
        private String email;
        private String twoFASecret;
        private String createdAt;
        private String updatedAt;
        private String id;
    }
}
