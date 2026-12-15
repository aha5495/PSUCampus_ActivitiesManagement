package com.example.ActivitiesDB_PennStateCampus.Model;

import org.springframework.stereotype.Component;

@Component
public class DiscoverEvent {
    private String title;
    private String dateText;
    private String locationText;
    private String campus;
    private String imageUrl;
    private String eventUrl;
    private String category;
    private String feeText;
    private boolean signUpMandatory;
    private boolean crossCampus;

    public DiscoverEvent() {
    }

    public DiscoverEvent(String title,
                         String dateText,
                         String locationText,
                         String campus,
                         String imageUrl,
                         String eventUrl,
                         String category,
                         boolean signUpMandatory,
                         boolean crossCampus) {
        this.title = title;
        this.dateText = dateText;
        this.locationText = locationText;
        this.campus = campus;
        this.imageUrl = imageUrl;
        this.eventUrl = eventUrl;
        this.category = category;
        this.signUpMandatory = signUpMandatory;
        this.crossCampus = crossCampus;
    }
    public DiscoverEvent(String title,
                         String dateText,
                         String locationText,
                         String imageUrl,
                         String eventUrl,
                         String category,
                         boolean signUpMandatory,
                         boolean crossCampus) {
        this.title = title;
        this.dateText = dateText;
        this.locationText = locationText;
        this.imageUrl = imageUrl;
        this.eventUrl = eventUrl;
        this.category = category;
        this.signUpMandatory = signUpMandatory;
        this.crossCampus = crossCampus;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDateText() {
        return this.dateText;
    }

    public String getLocationText() {
        return this.locationText;
    }

    public String getCampus() {
        return this.campus;
    }

    public String getFeeText() {
        return (this.feeText == null || this.feeText.isBlank()) ? "Check Event Listing" : this.feeText;
    }

    public void setFeeText(String feeText) {
        this.feeText = feeText;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getEventUrl() {
        return this.eventUrl;
    }

    public String getCategory() {
        return this.category;
    }

    public boolean isSignUpMandatory() {
        return this.signUpMandatory;
    }

    public boolean isCrossCampus() {
        return this.crossCampus;
    }
}
