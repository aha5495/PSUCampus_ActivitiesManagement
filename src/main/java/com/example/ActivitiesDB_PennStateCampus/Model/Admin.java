package com.example.ActivitiesDB_PennStateCampus.Model;

import com.example.ActivitiesDB_PennStateCampus.Repository.Security.Authenticator;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name="admin")
public class Admin extends Person{
    //Variables that an administrator would need typically to sign in include a username and password, alongside authentication;
    private long authenticationCode;
    private char[] charArr={'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z','A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z'};
    public Admin(){}
    public Admin(Credentials userCreds){
        //Error October 17:Built a constructor using the raw inputs of the UserCreds class--need to call the class itself;
        super(userCreds);
    }
    //A second constructor needed because we will actively be setting up the user's dynamic authentication code everytime admin signs in;
    public Admin(Credentials userCreds,long authenticationCode){
        super(userCreds);
        //Test variable for the authentication code,we will need to change it based on the demo results;
        this.authenticationCode=authenticationCode;
    }
    //Setters and Getters for the administrator;
    private void setCode(long authenticationCode){
        this.authenticationCode=authenticationCode;
    }
    private long getCode(){
        return this.authenticationCode;
    }
    //We will implement an authenticator portion in the administrator to confirm that the code entered is correct;
    private boolean verifyCode(long authenticationCode){
        //Quick Hack when string type conversion:Use needed.valueOf to convert, and make sure especially the primary variable recieves this;
        Authenticator validator=new Authenticator();
        return true;
    }
    @Override
    public void calculateCharge() {

    }

    @Override
    public String toString() {
        return "";
    }
}