package com.example.ActivitiesDB_PennStateCampus.Controller;

import com.example.ActivitiesDB_PennStateCampus.Model.DiscoverEvent;
import com.example.ActivitiesDB_PennStateCampus.Service.DiscoverEastEventService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DiscoverPennController {

    private final DiscoverEastEventService discoverEastEventService;

    public DiscoverPennController(DiscoverEastEventService discoverEastEventService) {
        this.discoverEastEventService = discoverEastEventService;
    }
    @GetMapping("/Base")
    public String showBase() {
        return "Base";
    }
    @GetMapping("/discoverPenn")
    public String showDiscoverPenn(Model model, HttpSession session) {
        String collegeCampus = (String) session.getAttribute("collegeCampus");

        if (collegeCampus == null || collegeCampus.isBlank()) {
            collegeCampus = "University Park";
        }

        List<DiscoverEvent> weeklyEvents =
                discoverEastEventService.getWeeklyEventsForCampus(collegeCampus);

        List<DiscoverEvent> signUpMandatoryEvents =
                discoverEastEventService.getSignUpMandatoryEvents(collegeCampus);

        List<DiscoverEvent> crossCampusEvents =
                discoverEastEventService.getCrossCampusEvents(collegeCampus);

        model.addAttribute("collegeCampus", collegeCampus);
        model.addAttribute("weeklyEvents", weeklyEvents);
        model.addAttribute("mandatoryEvents", signUpMandatoryEvents);
        model.addAttribute("crossCampusEvents", crossCampusEvents);

        return "DiscoverPenn";
    }
}