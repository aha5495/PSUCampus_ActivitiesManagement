package com.example.ActivitiesDB_PennStateCampus.Model;

import jakarta.persistence.Embeddable;

//Date:September 12,2026;
//Class:Birthday.java;
//Purpose:The birthday object used in our project to get the user's birthday without adding more into the classes;
@Embeddable
public class Birthday {
    private int month_num;
    private int day_num;
    private int year_num;
    //Constructor used;We need 3 constructors here because our Graduation date will not be in the traditional birthday format;
    public Birthday(int month_num,int day_num,int year_num){
        this.month_num=month_num;
        this.day_num=day_num;
        this.year_num=year_num;
    }
    public Birthday(int month_num,int year_num){
        this.month_num=month_num;
        this.year_num=year_num;
    }
    public Birthday(){}
    //Getters and Setters;
    public void setMonth(int month_num){
        this.month_num=month_num;
    }
    public int getMonth(){
        return this.month_num;
    }
    public void setDay(int day_num){
        this.day_num=day_num;
    }
    public int getDay(){
        return this.day_num;
    }
    public void setYear(int year_num){
        this.year_num=year_num;
    }
    public int getYear(){
        return this.year_num;
    }
    //All the methods possible that are used to return data in different formats;
    public String officialDOB(){
        return this.getMonth()+"/"+this.getDay()+"/"+this.getYear();
    }
    public String acceptanceDate(){
        return this.getMonth()+"/"+this.getYear();
    }
    public String graduationDate(){
        return this.getMonth()+"/"+this.getYear();
    }
    public String startofWork(){
        return this.getMonth()+"/"+this.getYear();
    }
}
