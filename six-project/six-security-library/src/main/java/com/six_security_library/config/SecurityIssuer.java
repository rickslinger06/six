package com.six_security_library.config;

import lombok.Data;
import org.springframework.context.annotation.Configuration;


public class SecurityIssuer {
    private String issuer;
    private String userClaim;
    private String audience;

    public SecurityIssuer() {
    }

    public SecurityIssuer(String issuer, String userClaim, String audience) {
        this.issuer = issuer;
        this.userClaim = userClaim;
        this.audience = audience;
    }

    public String getIssuer() {
        return issuer;
    }
    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }
    public String getUserClaim() {
        return userClaim;
    }
    public void setUserClaim(String userClaim) {
        this.userClaim = userClaim;
    }
    public String getAudience() {
        return audience;
    }
public void setAudience(String audience) {
        this.audience = audience;
    }


}
