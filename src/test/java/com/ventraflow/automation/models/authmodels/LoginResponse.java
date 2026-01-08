package com.ventraflow.automation.models.authmodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {

    private User user;
    private Tokens tokens;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class User {
        private String role;
        private String name;
        private String email;
        private String id;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Tokens {
        private Access access;
        private Refresh refresh;

        @Data
        public static class Access {
            private String token;
            private String expires;
        }

        @Data
        public static class Refresh {
            private String token;
            private String expires;
        }
    }
}
