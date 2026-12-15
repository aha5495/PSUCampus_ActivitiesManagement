package com.example.ActivitiesDB_PennStateCampus.Controller;

import com.example.ActivitiesDB_PennStateCampus.Model.DiscoverEvent;
import com.example.ActivitiesDB_PennStateCampus.Model.EventRegistration;
import com.example.ActivitiesDB_PennStateCampus.Repository.EventRepo.EventRegistrationRepository;
import com.example.ActivitiesDB_PennStateCampus.Service.EventRegistrationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class EventRegistrationController {

    private final EventRegistrationService registrationService;
    private final EventRegistrationRepository registrationRepo;

    public EventRegistrationController(EventRegistrationService registrationService,
                                       EventRegistrationRepository registrationRepo) {
        this.registrationService = registrationService;
        this.registrationRepo = registrationRepo;
    }

    @GetMapping("/eventDetails")
    public String viewEventDetails(@RequestParam String title,
                                   @RequestParam(defaultValue = "University Park") String campus,
                                   @RequestParam(defaultValue = "Date TBA") String dateText,
                                   @RequestParam(defaultValue = "Campus Location") String locationText,
                                   @RequestParam(defaultValue = "/images/PennSTATE.png") String imageUrl,
                                   @RequestParam(defaultValue = "false") boolean signUpMandatory,
                                   @RequestParam(defaultValue = "See Listing for Fee") String feeText,
                                   @RequestParam(defaultValue = "#") String eventUrl,
                                   HttpSession session,
                                   Model model) {

        String username = getActiveUsername(session);
        Optional<EventRegistration> existing = registrationService.findRegistration(username, title, campus, dateText);

        DiscoverEvent event = new DiscoverEvent(
                title, dateText, locationText, campus, imageUrl, eventUrl,
                signUpMandatory ? "Sign Up Mandatory" : "Weekly",
                signUpMandatory, false
        );
        event.setFeeText(feeText);

        model.addAttribute("event", event);
        model.addAttribute("isRegistered", existing.isPresent());
        model.addAttribute("isPaid", existing.map(EventRegistration::isPaymentCompleted).orElse(false));

        return signUpMandatory ? "paymentRequired_Event" : "freeEventReg";
    }

    @PostMapping("/event/register")
    public String registerSpot(@RequestParam String title,
                               @RequestParam String campus,
                               @RequestParam String dateText,
                               @RequestParam String locationText,
                               @RequestParam String imageUrl,
                               @RequestParam boolean signUpMandatory,
                               @RequestParam(defaultValue = "See Listing for Fee") String feeText,
                               @RequestParam String eventUrl,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        String username = getActiveUsername(session);
        registrationService.registerSpot(username, title, campus, dateText, locationText, feeText, signUpMandatory);

        redirectAttributes.addFlashAttribute("statusMessage", "Spot registered for " + title + "!");
        return buildRedirectUrl(title, campus, dateText, locationText, imageUrl, signUpMandatory, feeText, eventUrl, redirectAttributes);
    }

    @PostMapping("/event/pay")
    public String completePayment(@RequestParam String title,
                                  @RequestParam String campus,
                                  @RequestParam String dateText,
                                  @RequestParam String locationText,
                                  @RequestParam String imageUrl,
                                  @RequestParam boolean signUpMandatory,
                                  @RequestParam(defaultValue = "See Listing for Fee") String feeText,
                                  @RequestParam String eventUrl,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        String username = getActiveUsername(session);
        registrationService.completePayment(username, title, campus, dateText, locationText, feeText);

        redirectAttributes.addFlashAttribute("statusMessage", "Mandatory payment completed!");
        return buildRedirectUrl(title, campus, dateText, locationText, imageUrl, signUpMandatory, feeText, eventUrl, redirectAttributes);
    }

    @PostMapping("/event/withdraw")
    public String withdrawRegistration(@RequestParam String title,
                                       @RequestParam String campus,
                                       @RequestParam String dateText,
                                       @RequestParam String locationText,
                                       @RequestParam String imageUrl,
                                       @RequestParam boolean signUpMandatory,
                                       @RequestParam(defaultValue = "See Listing for Fee") String feeText,
                                       @RequestParam String eventUrl,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {

        String username = getActiveUsername(session);
        registrationService.withdrawRegistration(username, title, campus, dateText);

        redirectAttributes.addFlashAttribute("statusMessage", "Registration withdrawn.");
        return buildRedirectUrl(title, campus, dateText, locationText, imageUrl, signUpMandatory, feeText, eventUrl, redirectAttributes);
    }

    private String buildRedirectUrl(String title, String campus, String dateText, String locationText,
                                    String imageUrl, boolean signUpMandatory, String feeText,
                                    String eventUrl, RedirectAttributes attrs) {
        attrs.addAttribute("title", title);
        attrs.addAttribute("campus", campus);
        attrs.addAttribute("dateText", dateText);
        attrs.addAttribute("locationText", locationText);
        attrs.addAttribute("imageUrl", imageUrl);
        attrs.addAttribute("signUpMandatory", signUpMandatory);
        attrs.addAttribute("feeText", feeText);
        attrs.addAttribute("eventUrl", eventUrl);
        return "redirect:/eventDetails";
    }

    private String getActiveUsername(HttpSession session) {
        Object user = session.getAttribute("loggedInUsername");
        // Isolate guest sessions by session ID so test rows don't collide across sessions
        return (user != null) ? user.toString() : "guest_" + session.getId();
    }
}
