package com.example.ActivitiesDB_PennStateCampus.Model;

import com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo.QRCode_Decrypt;
import com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo.QRCode_Encrypt;
import jakarta.persistence.*;
import javafx.scene.image.ImageView;

import javafx.scene.image.Image;
import org.hibernate.validator.constraints.time.DurationMax;
import org.springframework.data.annotation.CreatedDate;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Random;

@Entity
@Table(name = "qr_codes") // Maps cleanly down into your PostgreSQL campus_db schema
public class QRCode {
    //Variables that a QRCode typically consists of;
    @Id // Defines the unique primary key layer
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Handles database auto-increment tracking
    private Long id;
    private String qrCodeWrapper; //Taking Image/View out because Spirng Boot apps do not sync well with images!
    //Our qrCode will need to be encrypted so that data below the ID is Strings;
    private String qrCodeData;
    private Long qrCodeId;
    private boolean isEncypted;
    @CreatedDate
    private LocalTime timeEncrypted;
    @CreatedDate
    private LocalTime timeDecrypted;
    @DurationMax
    private Duration durationAvailable;
    @Transient
    private Person intendedRecipient;
    private boolean isDecrypted;
    //Last step is to verify whether the user input matches the qrCodeId(being decrypted);
    private boolean userInputMatch;
    //Auxilary variables used in our authentication street phases;
    private char[] charArrSet;
    private char[] charArrSet2;
    private char[] numerics;
    private char[] special;
    @Transient
    private Object[] allInputs;
    private boolean encryptionExec;
    private boolean decryptionExec;

    //Constructors for the QR Code functionality;
    public QRCode(){

    }
    public QRCode(String qrCodeWrapper,String qrCodeData,long qrCodeId,boolean isEncypted,LocalTime timeEncrypted,LocalTime timeDecrypted,Duration durationAvailable,boolean isDecrypted,boolean userInputMatch){
        this.qrCodeWrapper=qrCodeWrapper;
        this.qrCodeData=qrCodeData;
        this.qrCodeId=qrCodeId;
        this.isEncypted=isEncypted;
        this.timeEncrypted=timeEncrypted;
        this.timeDecrypted=timeDecrypted;
        this.durationAvailable=durationAvailable;
        this.isDecrypted=isDecrypted;
        this.userInputMatch=userInputMatch;
    }
    //Add another Constructor to track the baseline attributes of the QRCode for both Encrypted and Decrypted;
    public QRCode(String qrCodeWrapper,String qrCodeData,LocalTime timeEncrypted,boolean isEncypted){
        this.qrCodeWrapper=qrCodeWrapper;
        this.qrCodeData=qrCodeData;
        this.timeEncrypted=timeEncrypted;
        this.isEncypted=isEncypted;
    }
    //Setters and Getters;
    public Long getID(){
        return this.id;
    }
    public void setLowerChars(char[] charArrSet){
        this.charArrSet=charArrSet;
    }
    public char[] getLowerChars(){
        return this.charArrSet;
    }
    public void setUpperChars(char[] charArrSet2){
        this.charArrSet2=charArrSet2;
    }
    public char[] getUpperChars(){
        return this.charArrSet2;
    }
    public void setNumbers(char[] numerics){
        this.numerics=numerics;
    }
    public char[] getNumbers(){
        return this.numerics;
    }
    public void setSpecialChars(char[] special){
        this.special=special;
    }
    public char[] getSpecial(){
        return this.special;
    }
    public void setAllPossible(Object[] allInputs){
        this.allInputs=allInputs;
    }
    public Object[] getAllPossible(){
        return this.allInputs;
    }
    public void setQRCodeBody(String qrCodeWrapper){
        qrCodeWrapper="/images/QuickResponse_Code.png";
        this.qrCodeWrapper=qrCodeWrapper;
    }
    public String getQRCodeBody(){
        return this.qrCodeWrapper;
    }
    //Our shortcut function that serves as one part for the initializer;
    public void setUpAlpha(){
        charArrSet= new char[]{'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'};
        charArrSet2= new char[26];
        for(int i=0;i<charArrSet.length;i++){
            //Implementation trial 2: We should call upon the individual character,and make it uppercase value for charArrSet2; WORKED
            char cand=Character.toUpperCase(charArrSet[i]);
            charArrSet2[i]=cand;
            //Our error was calling the toUpperCase() directly on the character tracked--Character.toUpperCase()/toLowerCase() is the expectation with a parameter of the character;
        }
        numerics=new char[]{'0','1','2','3','4','5','6','7','8','9'};
        special=new char[]{'`','!','@','#','$','%','^','&','*','(',')','_','+','{','}','|','\\',';',':','"','<','>','?','/','[',']','~',',','.'};
        //Seperation of the inputs in order to form into a multi-variable ArrayList
        allInputs=new Object[charArrSet.length+charArrSet2.length+special.length+numerics.length];
        //Creative,innovative way of making the inputs coagulated into the machine;
        int s=0;
        int maximum=0; //Maximum length is 91;
        //Refactoring the input factory because with an array we cannot do such with mixed variables;
        while(maximum<=allInputs.length-1){ //Challenge 2:Fix the warning;
            for(s=0;s<charArrSet.length;s++){
                allInputs[maximum]=charArrSet[s];
                maximum++;
            }
            resettracker(s);
            for(s=0;s<charArrSet2.length;s++){
                allInputs[maximum]=charArrSet2[s];
                maximum++;
            }
            resettracker(s);
            for(s=0;s<special.length;s++){
                allInputs[maximum]=special[s];
                maximum++;
            }
            resettracker(s);
            for(s=0;s<numerics.length;s++){
                //Debugging:Number does not seem to adequately fit into the arrayList--How can we fix this?
                int number=Integer.parseInt(String.valueOf(numerics[s]));
                allInputs[maximum]=number;
                maximum++;
            }
            //Write out what we already know;
            if(maximum>allInputs.length-1){
                break;
            }
        }
        //The testing for all inputs worked:In cases of multiple Objects,we should use the keyword "Object" inside the ArrayList;
    }
    //October 18:Initialization of the QRCode inner data;
    //Last minute hotfix:We needed to take the this.qrCodeData out of the init function because
    public void setQRData(String qrCodeData){
        //October 18:Problem Solving:We should solve this bug in that the input is constraint-wise supposed to be a character;
        setUpAlpha();
        /// October 18:We added all of our inputs into the allInputs, now we should find out how to set a completely unique QRData;
        Random random=new Random();
        int minAllowableLen=24;
        int maxAllowableLen=48;
        int length=random.nextInt(minAllowableLen,maxAllowableLen+1);
        StringBuilder tempCharBuffer=new StringBuilder();
        //We choose that our QRCode_Data length will be a perfectly random number between 36 and 48;
        for(int i = 0; i<=length; i++){
            Object cand=allInputs[random.nextInt(0,allInputs.length)];
            tempCharBuffer.append(cand);
            //End Condition;
            if(i==length+1){
                System.out.println("Buffer Overflow--terminating!!");
                break;
            }
        }
        //Converting the StringBuilder to String as our qrCodeData must be immutable;
        qrCodeData=tempCharBuffer.toString();
        this.qrCodeData=qrCodeData;
    }
    public void resettracker(int tracker){
        tracker=0;
    }
    public String getQRData(){
        return this.qrCodeData;
    }
    //Decryption equivalent of the classes--we convert our long Objects into values that indicate what exactly the user input should be;
    public void setQRCodeId(long qrCodeId){
        this.qrCodeId=qrCodeId;
    }
    public long getQRCodeId(){
        return this.qrCodeId;
    }
    public void setTimeEncrypted(LocalTime timeEncrypted){
        this.timeEncrypted=timeEncrypted;
    }
    public LocalTime getTimeEncrypted(){
        return this.timeEncrypted;
    }
    //Secondary Authentication mechanics:Decrypt function and the Encrypt function;
    public QRCode_Encrypt Encrypt_Data(){
        //Begin the encryption process because we have the encryption class declared above;
        QRCode_Encrypt encryptor=new QRCode_Encrypt(qrCodeWrapper,qrCodeData,timeEncrypted,isEncypted);
        Random random=new Random();
        //Plan:Set up random authentication shiftAmts to match with the efficiency we need;
        int shiftAmt=random.nextInt(random.nextInt(1,5),random.nextInt(5,20));
        StringBuilder encryptedWordTrack=new StringBuilder();
        String encryptedWord="";

        //Above constructor fails because the constructors for this class are more than 1, thus hard to pinpoint the source!-->Fix: The real root source is that the constructor types/order/value must be strictly the same;
        encryptor.setCharShift(shiftAmt); //Key Idea:The method types CAN be protected, but they must be inside the same exact packages and not in different areas!
        encryptor.Encrypt_QROriginal(qrCodeData,encryptedWord);
        encryptedWord=encryptor.getEncryptedFinal();
        //Correction:the full of Encryptor should flow AFTER the encrypt_QROriginal executes, because that would allow a sufficient window to update;
        encryptor=new QRCode_Encrypt(qrCodeWrapper,qrCodeData,timeEncrypted,isEncypted,shiftAmt,encryptedWordTrack,encryptedWord);
        //Printing out the word to ensure it has shown correctly and compiled in the way we want it;
        encryptionExec=true; //This variable is neccesary because it directly yields to the decryption done later on;
        return encryptor;
    }
    //Minor edit November 6: Since our Authenticator need to check if the QR Code is encrypted;
    public void setEncrypted(boolean isEncypted){
        this.isEncypted=isEncypted;
    }
    public boolean isEncypted(){
        return this.isEncypted;
    }
    public void Decrypt_Data(){
        //Professional Engineering Standards:WHAT IF the QR Code did not undergo encryption first?
        if(encryptionExec==false){
            //We cannot just throw a prompt that the compiler needs to do encrypt, because it is not human-input! We need to throw an error signifying that the decryption is not possible;
            throw new IllegalStateException("Encryption has not happened yet, thus it is impossible to decrypt this QRCode");
        }
        else{
            String encryptTransfer=Encrypt_Data().getEncryptedFinal();
        }
    }
}
