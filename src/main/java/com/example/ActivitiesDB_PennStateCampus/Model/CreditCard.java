package com.example.ActivitiesDB_PennStateCampus.Model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "creditCard_info")
public class CreditCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // This fixes the referencedColumnName = "id" error!
    private long CardNumber;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="month_num", column=@Column(name="expiry_month")),
            @AttributeOverride(name="year_num", column=@Column(name="expiry_year"))
    })
    private Birthday CardExpiryDate;
    private int CardCVV;
    private String cardCompanyName;
    public CreditCard(long CardNumber, Birthday CardExpiryDate, int CardCVV, String cardCompanyName){
        this.CardNumber=CardNumber;
        this.CardExpiryDate=CardExpiryDate;
        this.CardCVV=CardCVV;
        this.cardCompanyName=cardCompanyName;
    }
    protected CreditCard(){
    }
    //Setters and Getters for the Credit Card;
    public void setCardNumber(long CardNumber){
        //Error Handling: What could happen wrong with our Credit Card inputs(more than 16 digits);
        if(CardNumber>4999999999999999L || CardNumber<4000000000000000L){
            throw new IllegalArgumentException("Your credit card number is not in the correct format. The leading value must be 4");
        }
        else{
            this.CardNumber=CardNumber;
        }
    }
    public long getCardNumber(){
        return this.CardNumber;
    }
    public void setCardExpiryDate(Birthday CardExpiryDate){
        this.CardExpiryDate=CardExpiryDate;
    }
    public Birthday getCardExpiryDate(){
        return this.CardExpiryDate;
    }
    public void setCVV(int CardCVV){
        //Error Checking here: What if our cardCVV length is greater than 3?
        if(CardCVV>999 || CardCVV<100){
            throw new IllegalArgumentException("Your CVV is not in the correct format. The length must be 3");
        }
        this.CardCVV=CardCVV;
    }
    public int getCVV(){
        return this.CardCVV;
    }
    public void setCardCompanyName(String cardCompanyName){
        this.cardCompanyName=cardCompanyName;
    }
    public String getCardCompanyName(){
        return this.cardCompanyName;
    }
    //The method that allows us to see the Credit Card(Complete Information);
    public String completeInfo(){
        return "PIN Number: "+this.CardNumber+"\nCard Expiry Date: "+this.CardExpiryDate+"\nCard CVV: "+this.CardCVV+"\nCompany Name: "+this.cardCompanyName;
    }
    //Return the general Credit Card Information without a big overload;
    public String toString(){
        return "Company:"+this.getCardCompanyName()+"\nPIN Number:"+this.getCardNumber();
    }
}
