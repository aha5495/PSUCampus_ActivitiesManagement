package com.example.ActivitiesDB_PennStateCampus.Model;
import jakarta.persistence.*;
@Entity
@Table(name = "students")
public class Student extends Person{
    //Decision making: How could we implement the student subclass as well? What will be needed
    //during the login process or even when a user edits details?
    private String college_Yr;
    private String student_major;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="month_num", column=@Column(name="admission_month")),
            @AttributeOverride(name="day_num", column=@Column(name="admission_day", insertable=false, updatable=false)),
            @AttributeOverride(name="year_num", column=@Column(name="admission_year"))
    })
    private Birthday admission_Date;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="month_num", column=@Column(name="graduation_month")),
            @AttributeOverride(name="day_num", column=@Column(name="graduation_day", insertable=false, updatable=false)),
            @AttributeOverride(name="year_num", column=@Column(name="graduation_year"))
    })
    private Birthday graduation_Data;
    private double Cum_GPA; //We included the cumulative GPA here since some of the events could
    //be looking for a student's CGPA inside the classroom;
    /// Constructor Decision Making:We should include at least 4 constructors here;
    public Student(String FName,String MName,String LName,Birthday personBday,Credentials user_creds){
        super(FName,MName,LName,personBday,user_creds);
    }
    public Student(String FName,String MName,String LName,Birthday personBday,Credentials user_creds,String college_Yr,String student_major) {
        super(FName, MName, LName, personBday, user_creds);
        this.college_Yr = college_Yr;
        this.student_major = student_major;
    }
    public Student(String FName,String MName,String LName,Birthday personBday,Credentials user_creds,String college_Yr,String student_major,Birthday admission_Date,Birthday graduation_Data){
        super(FName,MName,LName,personBday,user_creds);
        this.college_Yr=college_Yr;
        this.student_major=student_major;
        this.admission_Date=admission_Date;
        this.graduation_Data=graduation_Data;
    }
    public Student(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge,String college_Yr,String student_major){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard,totalCharge);
        this.college_Yr=college_Yr;
        this.student_major=student_major;
    }
    public Student(String FName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge,String college_Yr,String student_major,Birthday admission_Date,Birthday graduation_Data){
        super(FName,LName,personBday,collegeCampus,user_creds,userCard);
        this.college_Yr=college_Yr;
        this.student_major=student_major;
        this.admission_Date=admission_Date;
        this.graduation_Data=graduation_Data;
    }
    public Student(String FName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,double totalCharge,String college_Yr,String student_major,Birthday admission_Date,Birthday graduation_Data,double Cum_GPA){
        super(FName,LName,personBday,collegeCampus,user_creds,userCard);
        this.college_Yr=college_Yr;
        this.student_major=student_major;
        this.admission_Date=admission_Date;
        this.graduation_Data=graduation_Data;
        this.Cum_GPA=Cum_GPA;
    }
    public Student(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard,String college_Yr,String student_major,Birthday admission_Date,Birthday graduation_Data,double Cum_GPA){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard);
        this.college_Yr=college_Yr;
        this.student_major=student_major;
        this.admission_Date=admission_Date;
        this.graduation_Data=graduation_Data;
        this.Cum_GPA=Cum_GPA;
    }
    public Student(Credentials user_creds){
        super(user_creds);
    }
    public Student(String FName,String MName,String LName,Birthday personBday,String collegeCampus,Credentials user_creds,CreditCard userCard){
        super(FName,MName,LName,personBday,collegeCampus,user_creds,userCard);
    }
    public Student() {
    }
    //Setters and Getters for the variables;
    public void setCollegeYear(String college_Yr){
        this.college_Yr=college_Yr;
    }
    public String getCollegeYear(){
        return this.college_Yr;
    }
    public void setStudentMajor(String student_major){
        this.student_major=student_major;
    }
    public String getMajor(){
        return this.student_major;
    }
    public void setAdmissionDate(Birthday admission_Date){
        this.admission_Date=admission_Date;
    }
    public Birthday getAdmissionDate(){
        return this.admission_Date;
    }
    public void setGraduationDate(Birthday graduation_Data){
        this.graduation_Data=graduation_Data;
    }
    public Birthday getGraduationDate(){
        return this.graduation_Data;
    }
    public void set_CGPA(double Cum_GPA){
        this.Cum_GPA=Cum_GPA;
    }
    public double getCGPA(){
        return this.Cum_GPA;
    }
    //We should implement the basics of the calculateCharge function here;
    @Override
    public void calculateCharge(){
        //Idea is to set the total charge initially for the Student to a $150.00;
        double student_startFee=150.00;
        double tax_amt=5.00;
        //Applying special conditions for the student based on standing,age,etc;
        double discount_per=0.00;
        if(this.getCollegeYear().equalsIgnoreCase("Freshman")|| this.getCollegeYear().equalsIgnoreCase("Sophomore")||this.getUserBirth().getYear()<2008){
            discount_per=0.00;
        }
        else if(this.getCollegeYear().equalsIgnoreCase("Junior")){
            discount_per=0.10;
        }
        else if(this.getCollegeYear().equalsIgnoreCase("Senior") || this.getUserBirth().getYear()>=2005){
            discount_per=0.30;
        }
        //We should now include our final implementation for what it is going to be;
        totalCharge=student_startFee-(student_startFee*discount_per)+tax_amt;
        this.setTotalCharge(totalCharge);
    }
    @Override
    public String toString(){
        if(super.getMiddleName()==null){
            return "Student Name:"+super.getFirstName()+" "+super.getLastName()+"\nBirthday:"+super.getUserBirth().officialDOB()+"\nCampus:"+super.getCollegeCampus()+"\nUsername:"+super.getUserCredentials().getUsername()+"\tPassword:"+super.getUserCredentials().getPassword()+"\nCollege Year:"+this.getCollegeYear()+"\nMajor:"+this.getMajor()+"\nAdmission Date:"+this.getAdmissionDate().acceptanceDate()+"\nGraduation Date:"+this.getGraduationDate().graduationDate()+"\nCGPA:"+this.getCGPA();
        }
        else{
            return "Student Name:"+super.getFirstName()+" "+super.getMiddleName()+" "+super.getLastName()+"\nBirthday:"+super.getUserBirth().toString()+"\nCampus:"+super.getCollegeCampus()+"\nUsername:"+super.getUserCredentials().getUsername()+"\tPassword:"+super.getUserCredentials().getPassword()+"\nCollege Year:"+this.getCollegeYear()+"\nMajor:"+this.getMajor()+"\nAdmission Date:"+this.getAdmissionDate().acceptanceDate()+"\nGraduation Date:"+this.getGraduationDate().graduationDate()+"\nCGPA:"+this.getCGPA();
        }
    }
    public String getStudentInformation(){
        //Smart method to avoid rewiting redundant lines of code;
        return this+"\nTotal Charge:"+this.getTotalCharge()+"\nStudent Credit Card:"+this.getUserCard().getCardNumber();
    }
}
