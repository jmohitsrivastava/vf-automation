package com.ventraflow.automation.models.usersmodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeleteResponse {

    private String message;    // API ka success/error message
    private boolean success;   // optional, agar API return karti hai
    private String error;      // optional, error detail ke liye

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ErrorDetail {
        private String code;
        private String description;
    }
}
