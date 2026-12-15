package com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo;

import com.example.ActivitiesDB_PennStateCampus.Model.QRCode;
import jakarta.persistence.Transient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class QRCode_Decrypt extends QRCode {
    //We are using NegativeOrZero to ensure that the decrypted character shift(if any) is not mistakenly positive that would encrypt;
    @NegativeOrZero(message="The caesar shift can only be 0(if no shift wanted) or less!")
    @Min(value=-10) //Hotfix:We will set the value at -10 for now because of the length of the numerical values array;
    @Max(value=0)
    private int charShiftAmt;
    //November 5:We needed an encryptionResult to effectively draw upon what the result of that code was and apply our fix to decrypt;
    @Transient
    private QRCode_Encrypt encryptRes;
    private StringBuilder decryptTracker;
    private String decryptData;
    private Character lowestChar;
    private int lowestCharVal;
    private Integer lowestInt;
    private int lowestNumericVal;
    //We use valid here because we would like to validate if the final_Decrypted value here is positive and to catch errors such as a negative code.
    @Valid
    @Positive(message="The decrypted value must be strictly greater than 0")
    private int final_Decrypted;

    public QRCode_Decrypt(
            String qrCodeWrapper,
            String qrCodeData,
            LocalTime timeEncrypted,
            boolean isEncypted,
            int charShiftAmt,
            QRCode_Encrypt encryptRes,
            StringBuilder decryptTracker,
            int final_Decrypted
    ) {
        super(qrCodeWrapper, qrCodeData, timeEncrypted, isEncypted);
        super.setUpAlpha();
        this.charShiftAmt = charShiftAmt;
        this.encryptRes = encryptRes;
        this.decryptTracker = decryptTracker;
        this.final_Decrypted = final_Decrypted;
    }

    private void setCharShiftAmt(int charShiftAmt) {
        if (charShiftAmt < -10 || charShiftAmt > 0) {
            throw new IllegalArgumentException("Shift amount must be between -10 and 0.");
        }

        this.charShiftAmt = charShiftAmt;
    }

    private int getCharShiftAmt() {
        return this.charShiftAmt;
    }

    protected String classifyVar(char c) {
        for (char lower : super.getLowerChars()) {
            if (lower == c) {
                return "LowerCase Letters";
            }
        }

        for (char upper : super.getUpperChars()) {
            if (upper == c) {
                return "UpperCase Letters";
            }
        }

        for (char number : super.getNumbers()) {
            if (number == c) {
                return "Numbers";
            }
        }

        for (char special : super.getSpecial()) {
            if (special == c) {
                return "Special Chars";
            }
        }

        return "Unknown";
    }

    private char[] getArrayByType(String typeData) {
        if (typeData.equals("LowerCase Letters")) {
            return super.getLowerChars();
        }
        else if (typeData.equals("UpperCase Letters")) {
            return super.getUpperChars();
        }
        else if (typeData.equals("Numbers")) {
            return super.getNumbers();
        }
        else {
            return super.getSpecial();
        }
    }

    protected int findDataPos(char c, char[] selectedArray) {
        for (int i = 0; i < selectedArray.length; i++) {
            if (selectedArray[i] == c) {
                return i;
            }
        }

        return -1;
    }
    //November 6 Tasks: We need to create 2 helper functions--one to find the least alphabet-numeric value and another to find the greater numeric-value;
    private void findLowestAlphabet(String decryptData){
        Map<Character, Integer> alphabetPositions = new HashMap<>();

        for (int i = 0; i < 26; i++) {
            alphabetPositions.put((char) ('a' + i), i);
            alphabetPositions.put((char) ('A' + i), i);
        }

        lowestChar = null;
        int lowestPosition = Integer.MAX_VALUE;

        for (int i = 0; i < decryptData.length(); i++) {
            char currentChar = decryptData.charAt(i);

            if (alphabetPositions.containsKey(currentChar)) {
                int currentPosition = alphabetPositions.get(currentChar);

                if (currentPosition < lowestPosition) {
                    lowestPosition = currentPosition;
                    lowestChar = currentChar;
                }
            }
        }

        if (lowestChar == null) {
            System.out.println("No alphabet character found.");
        }
        else {
            System.out.println("Lowest alphabet character: " + lowestChar);
            this.lowestChar=lowestChar;
        }
    }
    private Character getLowestAlphabet(){
        return this.lowestChar;
    }
    private int convertLowestCharToValue(char lowestChar) {
        if (!Character.isLetter(lowestChar)) {
            throw new IllegalArgumentException("lowestChar must be a letter.");
        }
        return (Character.toUpperCase(lowestChar) - 'A' + 1) * 10;
    }
    private void findLowestNumeric(String decryptData){
        Map<Character, Integer> numericPositions = new HashMap<>();

        for (int i = 0; i <= 9; i++) {
            numericPositions.put((char) ('0' + i), i);
        }

        lowestInt = null;
        int lowestValue = Integer.MAX_VALUE;

        for (int i = 0; i < decryptData.length(); i++) {
            char currentChar = decryptData.charAt(i);

            if (numericPositions.containsKey(currentChar)) {
                int currentValue = numericPositions.get(currentChar);

                if (currentValue < lowestValue) {
                    lowestValue = currentValue;
                    lowestInt = currentValue;
                }
            }
        }
        if (lowestInt == null) {
            System.out.println("No numeric character found.");
        }
        else {
            System.out.println("Lowest numeric character: " + lowestInt);
            this.lowestInt=lowestInt;
        }
    }
    private Integer getLowestNumeric() {
        return this.lowestInt;
    }
    //November 5 Helper function: We are going to use a process to efficiently track each character and apply the correct changes;
    private void parseEncryptedChars(String encData,int charShiftAmt){
        if(charShiftAmt==0) {
            decryptData=encData;
        }
        else{
            //Intentionally breaking the code using Character to see how it reacts;
            for(Character charCand:encData.toCharArray()) {
                String curType=classifyVar(charCand);
                char[] curArray=getArrayByType(curType);
                int dataPos=findDataPos(charCand,curArray); //Yellow warning caused by a null possibility in our helper function;
                //Means to create our new character currently strictly with SUBTRACTING;
                int newPos=dataPos+charShiftAmt;
                //Edge cases we will need:What if the current letter at tracking goes over the minimal bounds possible?
                if(newPos<0){
                    int maxLen=curArray.length-1; //Re-routed to the end because that is where overflow chars normally get placed;
                    newPos=maxLen+newPos;
                }
                Character newLetter=curArray[newPos];
                decryptTracker.append(newLetter);
            }
            decryptData=decryptTracker.toString();
        }
        this.decryptData=decryptData;
    }
    private String getStringDecrypted(){
        return this.decryptData;
    }
    //Other helper function, deriving from the previous portion;
    private void createQRNumber(int final_Decrypted,String decryptData){
        //Convert the decrypted data into a number using specific metrics;
        findLowestAlphabet(decryptData);
        findLowestNumeric(decryptData);

        Character lowestAlphabet = getLowestAlphabet();
        Integer lowestNumeric = getLowestNumeric();

        if (lowestAlphabet == null) {
            throw new IllegalArgumentException("Cannot create QR number because no alphabet character was found.");
        }

        if (lowestNumeric == null) {
            throw new IllegalArgumentException("Cannot create QR number because no numeric character was found.");
        }

        int lowestCharVal = convertLowestCharToValue(lowestAlphabet);

        this.final_Decrypted = lowestCharVal + lowestNumeric;
    }
    //The reason we are taking the Object instead of the raw String is because we plan to use the object's function(s) inside this function to decrypt;
    private void decryptQRCode(QRCode_Encrypt encryptRes,int final_Decrypted) {
        //November 5 Session: We are going to implement the decryption algorithm account for a case of 0 or more shifts!!;
        String rawEncrypt=encryptRes.getEncryptedFinal(); //IE.Audkoepfji938h668 shift 3-->Dxgnrhsmml362k992 no shift back-->49;
        parseEncryptedChars(rawEncrypt,charShiftAmt);
        createQRNumber(final_Decrypted,getStringDecrypted());
    }

    public int getFinalDecrypted() {
        return this.final_Decrypted;
    }

    public String decryptString(String encryptedData,int final_Decrypted) {
        decryptQRCode(encryptRes,final_Decrypted);

        return "Encrypted Code: " + encryptedData +
                "\nDecrypted Code: " + this.getFinalDecrypted();
    }
}