package com.example.ActivitiesDB_PennStateCampus.Repository.EventRepo;

import com.example.ActivitiesDB_PennStateCampus.Model.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    Optional<EventRegistration> findByUsernameAndEventTitle(String username, String eventTitle, String campus, String dateText);
    List<EventRegistration> findByUsername(String username);
}
