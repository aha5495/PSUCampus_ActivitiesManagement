package com.example.ActivitiesDB_PennStateCampus.Model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Embeddable
public class Address { //Address class, essential for our event information;
    //November 4 learning: Our Variables moved out of the student-mindset into a professional mindset of defensive-naming!
    @Column(name = "street_location",nullable = false)
    @PositiveOrZero(message="House value should be created than 0")
    @Size(min = 4, max = 10)
    private int destNum;
    @NotBlank(message = "Road name is required")
    @Size(max = 100, message = "Road name cannot exceed 100 characters")
    private String roadName;
    @Column(name = "city",nullable = false)
    @Size(min = 0, max = 100, message = "Optional but highly reccomended to put in the county")
    private String county;
    @Column(name = "state",nullable = false)
    @NotBlank(message = "State is required")
    @Size(min = 2, max = 10, message = "State can either be the valid abbriviation or a full name")
    private String state;
    //November 4:Modifying this variable into a String since an int like 0804 can be misinterpreted as 804;
    @Column(name = "zip",nullable = false)
    @NotBlank(message = "Zipcode required")
    @Size(min = 5, max = 5, message = "Zip code must be exactly 5 digits")
    private String zipCode;
    @Column(name = "country",nullable = false)
    @NotBlank(message = "Country is needed")
    private String country;
    @Column(name = "venue",nullable = false)
    @NotBlank(message = "Destination name is required")
    private String destinationName;
    //We do not need a details column because the details usually pop in the frontend;
    @Embedded
    private Details eventDetails;
    //We need a payment type variable in order to display how much the activity costs(if so)
    @PositiveOrZero(message="Event Cost is never allowed to be negative!")
    private BigDecimal eventCost;
    //November 4th: Constructors that will be used in the real-testing scenarios;
    public Address() {

    }
    public Address(int destNum, String roadName, String county, String state, String zipCode, String country, String destinationName) {
        this.destNum = destNum;
        this.roadName = roadName;
        this.county = county;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
        this.destinationName = destinationName;
    }
    public Address(int destNum, String roadName, String county, String state, String zipCode, String country, String destinationName,BigDecimal eventCost) {
        this.destNum = destNum;
        this.roadName = roadName;
        this.county = county;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
        this.destinationName = destinationName;
        this.eventCost=eventCost;
    }
    public Address(int destNum, String roadName, String county, String state, String zipCode, String country) {
        this.destNum = destNum;
        this.roadName = roadName;
        this.county = county;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }
    public Address(int destNum, String roadName, String county, String state, String zipCode, String country,BigDecimal eventCost) {
        this.destNum = destNum;
        this.roadName = roadName;
        this.county = county;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
        this.eventCost=eventCost;
    }
    //Setters and Getters
    public void setDestNum(int destNum) {
        this.destNum=destNum;
    }
    public int getDestNum() {
        return this.destNum;
    }
    public void setRoadName(String roadName) {
        this.roadName=roadName;
    }
    public String getRoadName() {
        return this.roadName;
    }
    public void setCounty(String county) {
        this.county=county;
    }
    public String getCounty() {
        return this.county;
    }
    public void setState(String state) {
        this.state=state;
    }
    public String getState() {
        return this.state;
    }
    public void setZipCode(String zipCode) {
        this.zipCode=zipCode;
    }
    public String getZipCode() {
        return this.zipCode;
    }
    public void setCountry(String country) {
        this.country=country;
    }
    public String getCountry() {
        return this.country;
    }
    public void setDestinationName(String destinationName) {
        this.destinationName=destinationName;
    }
    public String getDestinationName() {
        return this.destinationName;
    }
    private void setEventInfo(Details eventDetails){
        this.eventDetails=eventDetails;
    }
    public Details getEventInfo(){
        return this.eventDetails;
    }
    public void setEventCost(BigDecimal eventCost){
        this.eventCost=eventCost;
    }
    public BigDecimal getEventCost(){
        return this.eventCost;
    }
    //The methods that will be used to display the events Details in a more professional manner;
}
