package com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo;
import com.example.ActivitiesDB_PennStateCampus.Model.QRCode; //Needed to encrypt by a certain caesar cipher value;
import jakarta.validation.constraints.NotNull;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
//Encryption essentials for the project;
import java.sql.Time;
import java.time.LocalTime;

public class QRCode_Encrypt extends QRCode{
    //October 19: We are initializing out Encrypt parameters based on common sense;
    private int charShiftAmt;
    private StringBuilder encryptTracker;
    private String final_Encrypted;
    //November 2 Update:We need a rudimentary constructor for when the QRCode has just finished the basic setup stage;
    public QRCode_Encrypt(String qrCodeWrapper, String qrCodeData, LocalTime timeEncrypted, boolean isEncypted){
        super(qrCodeWrapper,qrCodeData,timeEncrypted,isEncypted);
    }
    //Constructor for QR_Code Encryption class;
    public QRCode_Encrypt(String qrCodeWrapper, String qrCodeData, LocalTime timeEncrypted, boolean isEncypted, int charShiftAmt, StringBuilder encryptTracker, String final_Encrypted){
        //Decision Making: We chose to use the constructor for the QRCode with the basics, because we are oonly in the encrypting stage;
        super(qrCodeWrapper,qrCodeData,timeEncrypted,isEncypted);
        this.charShiftAmt=charShiftAmt;
        this.encryptTracker=encryptTracker;
        this.final_Encrypted=final_Encrypted;
    }
    //October 21:Helper function for the encryption to check if the sole input,charShiftAmt entered was valid(matching,identical types);
    private boolean checkInputType(int charShiftAmt){
        boolean validInp=false;
        try{
            validInp=true;
        }
        catch(Exception e){
            validInp=false;
            throw new IllegalArgumentException("Not a valid input type,you typed in a non-integer");
        }
        return validInp;
    }
    //October 19:Setters and Getters for the QRCode_Encrypt class;
    @NotNull
    public void setCharShift(int charShiftAmt){
        //Failure state
        if(charShiftAmt>90 || !checkInputType(charShiftAmt)){ //!Integer.parseInt(...) did not work and "!" is not valid syntax for this condition;
            //Professional Engineering Practice: We are designing the outcomes for each unique case of exception/invalid input!
            if(charShiftAmt>90){
                throw new IllegalArgumentException("Your input value for the shifting values is too long,less than 91 characters permissible;");
            }
            else if(!checkInputType(charShiftAmt)){
                throw new IllegalArgumentException("You did not have a valid data type for the charShiftAmt! Must be only integers!");
            }
            //Testing block: What if BOTH conditions fail to clear the bar;
            else if((charShiftAmt>90) && !checkInputType(charShiftAmt)){
                throw new IllegalArgumentException("Both Conditions failed to clear the bar! Make sure your value is an integer AND is not a non-integer!");
            }
        }
        else{
            this.charShiftAmt=charShiftAmt;
        }
    }
    private int getCharShiftAmt(){
        return this.charShiftAmt;
    }
    //November 1 Helper Function: Checker to see if a specific variable in QRCodeData is in any of the containers;
    protected String classifyVar(Object c){
        //Mechanics of object classification:Find in which class the c lies in by parsing all the arrays;
        String[] ValidTypes= {"LowerCase Letters","UpperCase Letters","Numbers","Special Chars"};
        String type=null;
        if(c instanceof Character){
            //We should now check inside each of the arrays in our header class EFFICIENTLY;
            int tracker;
            for(tracker=0;tracker<=super.getAllPossible().length-1;tracker++){
                if(tracker<=26){
                    type=ValidTypes[0];
                    break;
                }
                else if(tracker>26 && tracker<=53){
                    type=ValidTypes[1];
                    break;
                }
                else if(tracker>63){
                    type=ValidTypes[3];
                    break;
                }
            }
        }
        else{
            type=ValidTypes[2];
        }
        return type;
    }
    //Another Helper function to tell what index the c variable is living on;
    protected int findDataPos(Object c,String typeData){
        int position=0;
        typeData=classifyVar(c);
        if(typeData.equals("LowerCase Letters")){
            //To fix the c error, we had to call upon out instanceOf fundementals and cast the Object c to a Character c for successful compilation;
            char t=(Character) c;
            for(int a=0;a<=super.getLowerChars().length-1;a++){
                if(super.getLowerChars()[a]==t){
                    position=a;
                    break;
                }
                else{
                    System.out.println("...");
                }
            }
        }
        else if(typeData.equals("UpperCase Letters")){
            char u=(Character) c;
            for(int test2=0;test2<=super.getUpperChars().length-1;test2++){
                if(super.getLowerChars()[test2]==u){
                    position=test2;
                    break;
                }
                else{
                    System.out.println("...");
                }
            }
        }
        else if(typeData.equals("Special Chars")){
            char v=(Character) c;
            for(int test3=0;test3<=super.getSpecial().length-1;test3++){
                if(super.getSpecial()[test3]==v){
                    position=test3;
                    break;
                }
                else{
                    System.out.println("...");
                }
            }
        }
        else{
            int w=(Integer) c;
            for(int finalOp=0;finalOp<=super.getSpecial().length-1;finalOp++){
                if(super.getSpecial()[finalOp]==w){
                    position=finalOp;
                    break;
                }
                else{
                    System.out.println("...");
                }
            }
        }
        return position;
    }
    //October 21 Tasks: We need to create an encryption function that considers the current letters inside the qrCodeData and encrypts them a certain value of +/-;
    public void Encrypt_QROriginal(String qrCodeData,String final_Encrypted){ //Edit:We took out the final_Encrypted string because in our QRCode class it would be hard to do so without an encryption function;
        //October 23: We need to ensure that the database shifts efficiently--so a HashMap is probably more efficient than a character array;
        for(int c=0;c<= qrCodeData.length()-1;c++){
            //Manual looping process--We must shift from each character to the charShiftAmt ahead/back value;
            //November 1:We are going to go above hardcoding the statements and use professional shortcuts;
            Object curData=qrCodeData.charAt(c);
            char newLet= 0;
            //Classification of the variable(s) for the purpose of automated translation;
            String typeData=classifyVar(curData);
            int positionChar=findDataPos(curData,typeData);
            int[] lenOFOps={super.getLowerChars().length,super.getUpperChars().length,super.getNumbers().length,super.getSpecial().length};
            int accordanceVal;
            //Conditional logic used for the purpose of mapping the correct accordance value
            if(typeData.equals("LowerCase Letters")){
                accordanceVal=super.getLowerChars().length;
            }
            else if(typeData.equals("UpperCase Letters")){
                accordanceVal=super.getUpperChars().length;
            }
            else if(typeData.equals("Special Chars")){
                accordanceVal=super.getSpecial().length;
            }
            else{
                accordanceVal=super.getNumbers().length;
            }
            //UPDATE: Dynamic usage of our variables because depending on the character, it could overflow to reach the end;
            accordanceVal-=charShiftAmt;
            //November 1 Revision: Effective boundary forming for our happy path era of encryption:When the letters are neat;
            if(positionChar<=accordanceVal){
                //Solved:A classic off-by-one issue, we needed to simply make 'c' rather than c+1;
                for(int o=c+1;o<=charShiftAmt+c;o++){
                    if(o<charShiftAmt){
                        System.out.println("Encrypted character not found yet");
                    }
                    else if(o==charShiftAmt){
                        newLet=qrCodeData.charAt(o);
                    }
                }
            }
            else{
                //How to make the data reboot if the positionChar is in a greater position;
                newLet=qrCodeData.charAt(positionChar-23);
            }
            encryptTracker.append(newLet);
            final_Encrypted=encryptTracker.toString();
        }
        this.final_Encrypted=final_Encrypted;
    }
    public String getEncryptedFinal(){
        return this.final_Encrypted;
    }
    //Final printing method required for the Encryption class;
    public String encryptString(){
        return "Original Code:"+super.getQRData()+"\n New Code:"+this.getEncryptedFinal();
    }
}
