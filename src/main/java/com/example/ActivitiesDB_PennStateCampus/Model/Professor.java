package com.example.ActivitiesDB_PennStateCampus.Model;
import jakarta.persistence.*;
//Important:Making a Java class into a POSTGRE SQL class requires us to make an entity;
@Entity
@Table(name = "professors")
public class Professor extends Person {
    @Column(name="prof Title")
    private String title;
    @Column(name="Expertise Domain")
    private String area_of_Expertise;
    @Column(name="Department")
    private String department;
    @Column(name="Office Room")
    private String officeLocation;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="month_num", column=@Column(name="start_month")),
            @AttributeOverride(name="day_num", column=@Column(name="start_day", insertable=false, updatable=false)),
            @AttributeOverride(name="year_num", column=@Column(name="start_year"))
    })
    //Update:This is optional for if the professor wants to add the date they started working;
    private Birthday startDate;
    private boolean tenured;
    //Constructors needed in decision making;
    public Professor(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge,String title,String area_of_Expertise,String officeLocation){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard,totalCharge);
        this.title=title;
        this.area_of_Expertise=area_of_Expertise;
        this.officeLocation=officeLocation;
    }
    public Professor(String FName,String LName,Birthday personBday,Credentials user_creds,CreditCard userCard,double totalCharge,String title,String area_of_Expertise,String officeLocation){
        super(FName,LName,personBday,user_creds,userCard,totalCharge);
        this.title=title;
        this.area_of_Expertise=area_of_Expertise;
        this.officeLocation=officeLocation;
    }
    public Professor(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge,String title,String area_of_Expertise,String department,String officeLocation,Birthday startDate,boolean tenured){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard,totalCharge);
        this.title=title;
        this.area_of_Expertise=area_of_Expertise;
        this.department=department;
        this.officeLocation=officeLocation;
        this.startDate=startDate;
        this.tenured=tenured;
    }
    public Professor(String FName,String LName,Birthday personBday,Credentials user_creds,CreditCard userCard,double totalCharge,String title,String area_of_Expertise,String department,String officeLocation,Birthday startDate,boolean tenured){
        super(FName,LName,personBday,user_creds,userCard,totalCharge);
        this.title=title;
        this.area_of_Expertise=area_of_Expertise;
        this.department=department;
        this.officeLocation=officeLocation;
        this.startDate=startDate;
        this.tenured=tenured;
    }
    public Professor(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,String title,String area_of_Expertise,String department,String officeLocation,Birthday startDate,boolean tenured){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard);
        this.title=title;
        this.area_of_Expertise=area_of_Expertise;
        this.department=department;
        this.officeLocation=officeLocation;
        this.startDate=startDate;
        this.tenured=tenured;
    }
    public Professor(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard);
    }
    public Professor() {
    }
    //Setters and Getters for the Professor-orientied variables;
    public void setTitle(String title){
        this.title=title;
    }
    public String getTitle(){
        return this.title;
    }
    public void setArea_of_Expertise(String area_of_Expertise){
        this.area_of_Expertise=area_of_Expertise;
    }
    public String getArea_of_Expertise(){
        return this.area_of_Expertise;
    }
    public void setDepartment(String department){
        this.department=department;
    }
    public String getDepartment(){
        return this.department;
    }
    public void setOfficeLocation(String officeLocation){
        this.officeLocation=officeLocation;
    }
    public String getOfficeLocation(){
        return this.officeLocation;
    }
    public void setStartDate(Birthday startDate,int month,int year){
        //Ensure that the professor's start date is strictly set to Month-Year format;
        startDate=new Birthday(month,year);
        this.startDate=startDate;
    }
    public Birthday getStartDate(){
        return this.startDate;
    }
    public void setTenured(boolean tenured){
        //Edit:We can implement this variable in our main program's start to make it FALSE;
        this.tenured=tenured;
    }
    public boolean getTenured(){
        return this.tenured;
    }
    //We are going to override the calculateCharge function here;
    @Override
    public void calculateCharge(){
        //Main variables to be accounted for when applying with the discount:Professor age,title/tenure;
        double startingFee=300.00;
        double tax_amt = 8.00;
        double discount_val=0.00;
        if (this.getTenured()) {
            discount_val = 0.25;
        }
        else if (this.getTitle().equalsIgnoreCase("Professor") ||
                this.getTitle().equalsIgnoreCase("Department Chair")) {
            discount_val = 0.15;
        }
        else if (this.getTitle().equalsIgnoreCase("Associate Professor")) {
            discount_val = 0.10;
        }
        else if (this.getTitle().equalsIgnoreCase("Assistant Professor")|| this.getTitle().equalsIgnoreCase("Teaching Assistant")) {
            discount_val = 0.05;
        }
        totalCharge = startingFee - (startingFee * discount_val) + tax_amt;
        this.setTotalCharge(totalCharge);
    }
    //Methods to be implemented;
    @Override
    public String toString(){
        if(super.getMiddleName()==null){
            return "Title:"+this.getTitle()+"\nProfessor Name:"+super.getFirstName()+" "+super.getLastName()+"\nBirthday:"+super.getUserBirth().officialDOB()+"\nCampus:"+super.getCollegeCampus()+"\nUsername:"+super.getUserCredentials().getUsername()+"\tPassword:"+super.getUserCredentials().getPassword()+"\nStart Date:"+this.getStartDate().startofWork()+"\nDepartment:"+this.getDepartment()+"\nOffice Location:"+this.getOfficeLocation()+"\nTenured:"+this.getTenured();
        }
        else{
            return "Title:"+this.getTitle()+"\nProfessor Name:"+super.getFirstName()+" "+super.getMiddleName()+" "+super.getLastName()+"\nBirthday:"+super.getUserBirth().officialDOB()+"\nCampus:"+super.getCollegeCampus()+"\nUsername:"+super.getUserCredentials().getUsername()+"\tPassword:"+super.getUserCredentials().getPassword()+"\nStart Date:"+this.getStartDate().startofWork()+"\nDepartment:"+this.getDepartment()+"\nOffice Location:"+this.getOfficeLocation()+"\nTenured:"+this.getTenured();
        }
    }
    public String professorRegistration(){
        //Smart method to avoid rewiting redundant lines of code, and we call the this.get
        return this+"\nTotal Charge:"+this.getTotalCharge()+"\nProfessor Credit Card:"+this.getUserCard().getCardNumber();
    }
}
