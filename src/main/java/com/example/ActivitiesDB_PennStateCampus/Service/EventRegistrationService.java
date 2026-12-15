package com.example.ActivitiesDB_PennStateCampus.Service;

import com.example.ActivitiesDB_PennStateCampus.Model.EventRegistration;
import com.example.ActivitiesDB_PennStateCampus.Repository.EventRegistrationRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepo;

    public EventRegistrationService(EventRegistrationRepository registrationRepo) {
        this.registrationRepo = registrationRepo;
    }

    public Optional<EventRegistration> findRegistration(String username, String eventTitle, String campus, String dateText) {
        return registrationRepo.findByUsernameAndEventTitleAndCampusAndDateText(username, eventTitle, campus, dateText);
    }

    public void registerSpot(String username, String title, String campus,
                             String dateText, String locationText, String feeText,
                             boolean paymentRequired) {
        if (findRegistration(username, title, campus, dateText).isEmpty()) {
            EventRegistration reg = new EventRegistration(
                    username, title, campus, dateText, locationText, feeText, paymentRequired
            );
            registrationRepo.save(reg);
        }
    }

    public void completePayment(String username, String title, String campus,
                                String dateText, String locationText, String feeText) {
        EventRegistration reg = findRegistration(username, title, campus, dateText)
                .orElse(new EventRegistration(username, title, campus, dateText, locationText, feeText, true));
        reg.setPaymentCompleted(true);
        registrationRepo.save(reg);
    }

    public void withdrawRegistration(String username, String title, String campus, String dateText) {
        findRegistration(username, title, campus, dateText)
                .ifPresent(registrationRepo::delete);
    }
}
