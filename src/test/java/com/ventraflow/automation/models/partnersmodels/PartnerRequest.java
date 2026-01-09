package com.ventraflow.automation.models.partnersmodels;

import lombok.Data;

import java.util.List;

@Data
public class PartnerRequest {
    private String name;
    private String as2Id;
    private String x509Alias;
    private String email;
    private String isaQualifier;
    private List<String> isaIdentifier;
    private List<String> gsIdentifier;
}
