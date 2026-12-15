package com.example.ActivitiesDB_PennStateCampus.Repository.Security;

public class QRAuthenticationResult {
    private final boolean authenticated;
    private final String message;

    public QRAuthenticationResult(boolean authenticated, String message) {
        this.authenticated = authenticated;
        this.message = message;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public String getMessage() {
        return message;
    }
}
