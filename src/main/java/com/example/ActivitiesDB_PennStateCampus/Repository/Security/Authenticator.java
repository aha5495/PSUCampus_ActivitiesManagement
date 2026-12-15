package com.example.ActivitiesDB_PennStateCampus.Repository.Security;

import com.example.ActivitiesDB_PennStateCampus.Model.QRCode;
import com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo.QRCode_Decrypt;

import java.time.Duration;
import java.time.LocalTime;

public class Authenticator {
    private static final long QR_CODE_EXPIRATION_MINUTES = 5;

    public QRAuthenticationResult authenticate(QRCode qrCode, QRCode_Decrypt decryptor) {
        if (qrCode == null) {
            return new QRAuthenticationResult(false, "QR code cannot be null.");
        }

        if (!qrCode.isEncypted()) {
            return new QRAuthenticationResult(false, "QR code was not encrypted.");
        }

        if (qrCode.getTimeEncrypted() == null) {
            return new QRAuthenticationResult(false, "QR code does not have an encryption timestamp.");
        }

        long minutesSinceEncryption = Duration
                .between(qrCode.getTimeEncrypted(), LocalTime.now())
                .toMinutes();

        if (minutesSinceEncryption > QR_CODE_EXPIRATION_MINUTES) {
            return new QRAuthenticationResult(false, "QR code has expired.");
        }

        if (decryptor == null) {
            return new QRAuthenticationResult(false, "Decryptor cannot be null.");
        }

        int decryptedValue = decryptor.getFinalDecrypted();

        if (decryptedValue <= 0) {
            return new QRAuthenticationResult(false, "Decrypted QR value is invalid.");
        }

        return new QRAuthenticationResult(true, "QR code authenticated successfully.");
    }
}