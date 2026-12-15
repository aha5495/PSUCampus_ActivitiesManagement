package com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo;

import com.example.ActivitiesDB_PennStateCampus.Model.QRCode;
import org.springframework.beans.factory.annotation.Autowired;
//We will need this dependency because we need to be able to take the entity's attribute and use it in our big method;
import com.example.ActivitiesDB_PennStateCampus.Model.Admin;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
public class QRCodeService {

    @Autowired
    QRCode_Repository qrRepo;
    //Error tracking:Used wrong service,@InjectService for the administrator;@InjectService used for Hibernate stages only;
    Admin la_Administratore;
    //Learning Unit:Test the schema using the PostMapping attribute for both the save and getQRCodeByUser methods;
    @PostMapping
    //Save the available QR Code generated however it got generated;
    private QRCode saveQRCode(QRCode qr_Bar){
        return qrRepo.save(qr_Bar);
    }
    //Practice using the findAll() method to identify the specific QR Code that we generated just then;
    private List<QRCode> findbyAll(){
        return qrRepo.findAll();
    }
    /*
    @PostMapping
    private QRCode getQRByAdmin(){
        return qrRepo.findQRByAdmin(la_Administratore);
    }
    private QRCode updateQRCode(QRCode qr_Bar){
        return qrRepo.generateNewQR(la_Administratore);
    }
    */
}
