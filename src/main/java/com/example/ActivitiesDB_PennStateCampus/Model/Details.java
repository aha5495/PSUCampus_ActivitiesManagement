package com.example.ActivitiesDB_PennStateCampus.Model;

import jakarta.validation.constraints.NotBlank;

public class Details {
    //For the events that occur on multiple Penn State Campuses, we need multiple forms of descriptions(basic and lengthy);
    @NotBlank(message = "Event Description is required")
    private String basic_Description;
    @NotBlank(message="Mandatory usage of a longer description needed for clarity")
    private String lengthyDesc;
    //Hibernate JPA constructor according to professional engineering practices;
    public Details(){}
    //The real constructors are blow and we will need more than 1 cause of the various displays that can be shown in real life;
    public Details(String basic_Description,String lengthyDesc){
        this.basic_Description=basic_Description;
        this.lengthyDesc=lengthyDesc;
    }
    //Constructor for when we go to the hopeage and have not clicked a specific event(s);
    public static Details withBasic(String basic_Description){
        Details details=new Details();
        details.basic_Description=basic_Description;
        return details;
    }
    //November 4 Note:How we are supposed to fix an error that comes due to 2 different consturctors with the same data type?
    public static Details withLong(String lengthyDesc){
        Details details=new Details();
        details.lengthyDesc=lengthyDesc;
        return details;
    }
    //Setters and Getters;
    public void setBasic_Description(String basic_Description){
        this.basic_Description=basic_Description;
    }
    public String getBasic_Description(){
        return this.basic_Description;
    }
    public void setLengthyDesc(String lengthyDesc){
        this.lengthyDesc=lengthyDesc;
    }
    public String getLengthyDesc(){
        return this.lengthyDesc;
    }
    //Method used for returning details regardin this event;
    public String shortDesc(){
        return this.getBasic_Description();
    }
    public String longDesc(){
        return this.getLengthyDesc();
    }
}
