package com.example.ActivitiesDB_PennStateCampus.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SignupController {

    private final SiteConnector siteConnector;

    public SignupController(SiteConnector siteConnector) {
        this.siteConnector = siteConnector;
    }

    @PostMapping("/signup")
    public String handleUserSignup(
            @RequestParam("email") String email,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            RedirectAttributes redirectAttributes) {

        // Execute Tasks 1-3 with a 3000ms (3 second) timeout limit
        boolean userExist = siteConnector.verifyUserExistence(email, firstName,lastName, 3000);

        if (userExist) {
            // Task 4: User verified -> proceed to the specifics on the app
            redirectAttributes.addFlashAttribute("verifiedEmail", email);
            return "redirect:/app/specifics";
        } else {
            // Task 5: Unverifiable, timed out, or user does not exist -> redirect to homepage
            redirectAttributes.addFlashAttribute("error", "User could not be verified. Please try again.");
            return "redirect:/";
        }
    }
}