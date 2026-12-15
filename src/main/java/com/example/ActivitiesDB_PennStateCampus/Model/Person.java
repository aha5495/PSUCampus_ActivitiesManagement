package com.example.ActivitiesDB_PennStateCampus.Model;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Person {
    //September 20: We are creating a database table,hence we called ID and Generated Value;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Required Database Primary Key
    //September 12: Starting the design of our Model classes;Middle Name is optional for the person;
    private String FName;
    private String MName;
    private String LName;
    @Embedded // Automatically embeds month_num, day_num, year_num
    @AttributeOverrides({
            @AttributeOverride(name="month_num", column=@Column(name="birth_month")),
            @AttributeOverride(name="day_num", column=@Column(name="birth_day")),
            @AttributeOverride(name="year_num", column=@Column(name="birth_year"))
    })
    private Birthday personBday;
    private String collegeCampus;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "credential_id", referencedColumnName = "id")
    private Credentials user_creds;
    //Optional section:Usage of Credit Cards if the user would like to contribute by adding events;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "credit_card_id", referencedColumnName = "id")
    private CreditCard userCard;
    protected double totalCharge; //Ties into our credit card--how much to be paid depends on a person's age and standing(administrator excluded);
    //Constructor creation--we are looking to create 3 constructors(sign up with or without credit card component,login);
    public Person(String FName,String LName,String MName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge){
        this.FName=FName;
        this.MName=MName;
        this.LName=LName;
        this.personBday=personBday;
        this.collegeCampus=collegeCampus;
        this.user_creds=user_creds;
        this.userCard=userCard;
        this.totalCharge=totalCharge;
    }
    public Person(String FName,String LName,Birthday personBday,Credentials user_creds,CreditCard userCard,double totalCharge){
        this.FName=FName;
        this.LName=LName;
        this.personBday=personBday;
        this.user_creds=user_creds;
        this.userCard=userCard;
        this.totalCharge=totalCharge;
    }
    public Person(String FName,String MName,String LName,Birthday personBday,Credentials user_creds){
        this.FName=FName;
        this.MName=MName;
        this.LName=LName;
        this.personBday=personBday;
        this.user_creds=user_creds;
    }
    public Person(String FName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard){
        this.FName=FName;
        this.LName=LName;
        this.personBday=personBday;
        this.collegeCampus=collegeCampus;
        this.user_creds=user_creds;
        this.userCard=userCard;
    }
    public Person(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard){
        this.FName=FName;
        this.MName=MName;
        this.LName=LName;
        this.personBday=personBday;
        this.collegeCampus=collegeCampus;
        this.user_creds=user_creds;
        this.userCard=userCard;
    }
    public Person(){}
    //Used for Login purposes only, as the user has their username and password and this is typical of only requiring username and password;
    public Person(Credentials user_creds){
        this.user_creds=user_creds;
    }
    //Setters and Getters;
    public void setFirstName(String FName){
        this.FName=FName;
    }
    public String getFirstName(){
        return this.FName;
    }
    public void setMiddleName(String MName){
        this.MName=MName;
    }
    public String getMiddleName(){
        return this.MName;
    }
    public void setLastName(String LName){
        this.LName=LName;
    }
    public String getLastName(){
        return this.LName;
    }
    public void setUserBirth(Birthday personBday){
        this.personBday=personBday;
    }
    public Birthday getUserBirth(){
        return this.personBday;
    }
    public void setCollegeCampus(String collegeCampus){
        this.collegeCampus=collegeCampus;
    }
    public String getCollegeCampus(){
        return this.collegeCampus;
    }
    public void setUserCreds(Credentials user_creds){
        this.user_creds=user_creds;
    }
    public Credentials getUserCredentials(){
        return this.user_creds;
    }
    //This portion is completely non-mandatory,especially if the user doesn't want to set their Credit Card at the start;
    public void setCreditCard(CreditCard userCard){
        this.userCard=userCard;
    }
    public CreditCard getUserCard() {
        return this.userCard;
    }
    //Declaration is neccesary in the superclass:Refresher!!
    public void setTotalCharge(double totalCharge){
        this.totalCharge=totalCharge;
    }
    public abstract void calculateCharge();
    //We are intentionally keeping the getCharge function because it is directly tied to the previous function and we can return the charge using superClass in the subclass functions;
    public double getTotalCharge(){
        return this.totalCharge;
    }
    public abstract String toString();
}
