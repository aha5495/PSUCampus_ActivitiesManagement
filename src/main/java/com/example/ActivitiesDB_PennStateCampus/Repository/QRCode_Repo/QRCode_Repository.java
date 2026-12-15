package com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo;

import com.example.ActivitiesDB_PennStateCampus.Model.Admin;
import com.example.ActivitiesDB_PennStateCampus.Model.QRCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Repository
public interface QRCode_Repository extends JpaRepository<QRCode, Long> {
    // Under the hood, this single interface grants you full database CRUD operations out of the box!
}
