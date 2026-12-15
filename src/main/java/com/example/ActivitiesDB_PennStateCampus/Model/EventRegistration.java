package com.example.ActivitiesDB_PennStateCampus.Model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_registrations")
public class EventRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String eventTitle;
    private String campus;
    private String dateText;
    private String locationText;
    private String feeText;
    private boolean paymentRequired;
    private boolean paymentCompleted;
    private LocalDateTime registeredAt;

    public EventRegistration() {}

    public EventRegistration(String username, String eventTitle, String campus,
                             String dateText, String locationText, String feeText,
                             boolean paymentRequired) {
        this.username = username;
        this.eventTitle = eventTitle;
        this.campus = campus;
        this.dateText = dateText;
        this.locationText = locationText;
        this.feeText = feeText;
        this.paymentRequired = paymentRequired;
        this.paymentCompleted = !paymentRequired;
        this.registeredAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEventTitle() { return eventTitle; }
    public String getCampus() { return campus; }
    public String getDateText() { return dateText; }
    public String getLocationText() { return locationText; }
    public String getFeeText() { return feeText; }
    public boolean isPaymentRequired() { return paymentRequired; }
    public boolean isPaymentCompleted() { return paymentCompleted; }
    public void setPaymentCompleted(boolean paymentCompleted) { this.paymentCompleted = paymentCompleted; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
}
