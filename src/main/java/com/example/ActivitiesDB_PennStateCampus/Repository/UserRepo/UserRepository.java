package com.example.ActivitiesDB_PennStateCampus.Repository.UserRepo;

import com.example.ActivitiesDB_PennStateCampus.Model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<Person, Long> {
    // Inherits database read/write capabilities automatically!
}