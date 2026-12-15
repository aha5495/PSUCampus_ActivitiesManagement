package com.example.ActivitiesDB_PennStateCampus.Model;

//Date:September 12,2026;
//Class:Credentials.java;
//Purpose:This class is an object used to create the user's account particularly when they sign up;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_credentials")
public class Credentials {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // This fixes the referencedColumnName = "id" error!
    private String username_inp;
    private String domain;
    private String password;
    //Constructors in the Credentials are going to need to be different because the difference lies whether the user is signing up or logging into the event;
    public Credentials(String username_inp,String domain,String password){
        this.username_inp=username_inp;
        this.domain=domain;
        this.password=password;
    }
    public Credentials(String username_inp,String password){
        this.username_inp=username_inp;
        this.password=password;
    }
    // CRITICAL: Chose to make credentials protected;
    public Credentials() {
    }
    //Setters and Getters;
    public void setUsername(String username_inp){
        this.username_inp=username_inp;
    }
    public String getUsername(){
        return this.username_inp;
    }
    public void setDomain(String domain){
        domain="@psu.edu"; //Hardcoded lawful domain,but others apply later;
        this.domain=domain;
    }
    public String getDomain(){
        return this.domain;
    }
    public void setPassword(String password){
        this.password=password;
    }
    public String getPassword(){
        return this.password;
    }
    //Return the toString representation of the Email/Credentials class;
    public String toString(){
        return this.getUsername()+this.getDomain()+"\n"+this.getPassword();
    }
    //Login diplsy method;
    public void loginInfo(){
        System.out.println("Username:"+this.getUsername()+"\nPassword:"+this.getPassword());
    }
}
