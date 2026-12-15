package com.example.ActivitiesDB_PennStateCampus.Model;
//Aravind Alwar
//November 3,2026;
//Class:Event.java

import org.springframework.stereotype.Component;
@Component
public class Event {
    private String title;
    private Birthday date;
    private Address location;
    private String campus;
    private String imageUrl;
    private String eventUrl;
    private String category;
    private boolean signUpMandatory;
    private boolean crossCampus;

    public Event() {
    }

    public Event(String title,
                 Birthday date,
                 Address location,
                 String campus,
                 String imageUrl,
                 String eventUrl,
                 String category,
                 boolean signUpMandatory,
                 boolean crossCampus) {
        this.title = title;
        this.date = date;
        this.location = location;
        this.campus = campus;
        this.imageUrl = imageUrl;
        this.eventUrl = eventUrl;
        this.category = category;
        this.signUpMandatory = signUpMandatory;
        this.crossCampus = crossCampus;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Birthday getDate() {
        return this.date;
    }

    public void setDate(Birthday date) {
        this.date = date;
    }

    public Address getLocation() {
        return this.location;
    }

    public void setLocation(Address location) {
        this.location = location;
    }

    public String getCampus() {
        return this.campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getEventUrl() {
        return this.eventUrl;
    }

    public void setEventUrl(String eventUrl) {
        this.eventUrl = eventUrl;
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isSignUpMandatory() {
        return this.signUpMandatory;
    }

    public void setSignUpMandatory(boolean signUpMandatory) {
        this.signUpMandatory = signUpMandatory;
    }

    public boolean isCrossCampus() {
        return this.crossCampus;
    }

    public void setCrossCampus(boolean crossCampus) {
        this.crossCampus = crossCampus;
    }
}