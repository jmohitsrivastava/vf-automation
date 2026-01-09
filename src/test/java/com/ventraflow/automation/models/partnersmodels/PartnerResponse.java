package com.ventraflow.automation.models.partnersmodels;


import java.util.List;

public class PartnerResponse {

    private Partner partner;

    // getters & setters
    public Partner getPartner() { return partner; }
    public void setPartner(Partner partner) { this.partner = partner; }

    public static class Partner {
        private String id;
        private String name;
        private String as2Id;
        private String x509Alias;
        private String email;
        private String status;
        private String myCompany;
        private List<String> isaIdentifier;
        private List<String> gsIdentifier;
        private String createdAt;
        private String updatedAt;
        private String createdBy;
        private String updatedBy;

        // getters & setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getAs2Id() { return as2Id; }
        public void setAs2Id(String as2Id) { this.as2Id = as2Id; }

        public String getX509Alias() { return x509Alias; }
        public void setX509Alias(String x509Alias) { this.x509Alias = x509Alias; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getMyCompany() { return myCompany; }
        public void setMyCompany(String myCompany) { this.myCompany = myCompany; }

        public List<String> getIsaIdentifier() { return isaIdentifier; }
        public void setIsaIdentifier(List<String> isaIdentifier) { this.isaIdentifier = isaIdentifier; }

        public List<String> getGsIdentifier() { return gsIdentifier; }
        public void setGsIdentifier(List<String> gsIdentifier) { this.gsIdentifier = gsIdentifier; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

        public String getUpdatedBy() { return updatedBy; }
        public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    }

}

