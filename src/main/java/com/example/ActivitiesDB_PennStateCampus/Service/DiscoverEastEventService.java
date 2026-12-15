package com.example.ActivitiesDB_PennStateCampus.Service;

import com.example.ActivitiesDB_PennStateCampus.Model.DiscoverEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DiscoverEastEventService {

    private static final String EAST_BASE = "https://discovereast." + "psu.edu";
    private static final String MAIN_BASE = "https://discover." + "psu.edu";
    private static final String WEST_BASE = "https://discoverwest." + "psu.edu";
    private static final String IMAGE_CDN = "https://se-images.campuslabs." + "com/clink/images/";

    private final RestTemplate restTemplate = new RestTemplate();

    // 1. Weekly Events: Current week + next week (2 weeks max) for the selected campus
    public List<DiscoverEvent> getWeeklyEventsForCampus(String campus) {
        String activeCampus = (campus == null || campus.isBlank()) ? "Brandywine" : campus.trim();
        return fetchTwoWeekEvents(
                getPortalBase(activeCampus),
                getBranchId(activeCampus),
                activeCampus,
                false
        );
    }

    // 2. Sign-Up Mandatory Events: Same 2-week window, filtered to RSVP/registration-required events
    public List<DiscoverEvent> getSignUpMandatoryEvents(String campus) {
        List<DiscoverEvent> mandatory = new ArrayList<>(
                getWeeklyEventsForCampus(campus).stream()
                        .filter(DiscoverEvent::isSignUpMandatory)
                        .toList()
        );

        // If the local campus has no mandatory sign-up events this week, pull from sister campuses
        if (mandatory.isEmpty()) {
            mandatory.addAll(getCrossCampusEvents(campus).stream()
                    .filter(DiscoverEvent::isSignUpMandatory)
                    .toList());
        }
        return mandatory;
    }

    // 3. Cross-Campus Events: Same 2-week window across Brandywine, Beaver, Main, and Abington
    public List<DiscoverEvent> getCrossCampusEvents(String currentCampus) {
        String activeCampus = (currentCampus == null || currentCampus.isBlank()) ? "Brandywine" : currentCampus.trim();
        Map<String, DiscoverEvent> uniqueCrossEvents = new LinkedHashMap<>();

        for (String campus : List.of("Brandywine", "Beaver", "University Park", "Abington")) {
            if (!isSameCampus(campus, activeCampus)) {
                List<DiscoverEvent> campusEvents = fetchTwoWeekEvents(
                        getPortalBase(campus),
                        getBranchId(campus),
                        campus,
                        true
                );
                for (DiscoverEvent ev : campusEvents) {
                    uniqueCrossEvents.putIfAbsent(ev.getEventUrl(), ev);
                }
            }
        }

        return new ArrayList<>(uniqueCrossEvents.values());
    }

    @SuppressWarnings("unchecked")
    private List<DiscoverEvent> fetchTwoWeekEvents(String baseUrl, String branchId, String campusName, boolean forceCrossCampus) {
        List<DiscoverEvent> events = new ArrayList<>();
        try {
            OffsetDateTime startOfCurrentWeek = OffsetDateTime.now()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                    .withHour(0).withMinute(0).withSecond(0).withNano(0);
            OffsetDateTime endOfNextWeek = startOfCurrentWeek.plusWeeks(2);

            String startsAfter = URLEncoder.encode(
                    startOfCurrentWeek.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    StandardCharsets.UTF_8
            );
            String endsBefore = URLEncoder.encode(
                    endOfNextWeek.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    StandardCharsets.UTF_8
            );

            StringBuilder apiUrl = new StringBuilder(baseUrl)
                    .append("/api/discovery/event/search?orderByField=startsOn&orderByDirection=ascending")
                    .append("&status=Approved&take=100")
                    .append("&startsAfter=").append(startsAfter)
                    .append("&endsBefore=").append(endsBefore);

            if (!branchId.isEmpty()) {
                apiUrl.append("&branchIds%5B0%5D=").append(branchId);
            }

            Map<String, Object> response = restTemplate.getForObject(URI.create(apiUrl.toString()), Map.class);
            if (response == null || !response.containsKey("value")) {
                return events;
            }

            List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("value");
            for (Map<String, Object> item : items) {
                String imgPath = str(item.get("imagePath"));
                if (imgPath.isEmpty()) {
                    continue;
                }

                String title = str(item.get("name"));
                if (title.isEmpty()) continue;

                String imageUrl = "/images/PennSTATE.png";
                String dateText = formatEventDate(str(item.get("startsOn")));
                String locationText = str(item.get("location")).isEmpty() ? campusName : str(item.get("location"));
                String desc = str(item.get("description"));
                String eventUrl = baseUrl + "/event/" + str(item.get("id"));
                // Declare combined BEFORE checking keywords
                String combined = (title + " " + desc).toLowerCase();
                String feeText = extractFee(desc);
                boolean hasDollarFee = feeText.startsWith("$") && !feeText.startsWith("$0.00");

                boolean signUpMandatory = hasDollarFee
                        || combined.contains("rsvp")
                        || combined.contains("register")
                        || combined.contains("sign up")
                        || combined.contains("ticket")
                        || item.get("rsvpSettings") != null;

                boolean crossCampus = forceCrossCampus || combined.contains("global") || combined.contains("all campuses");
                String category = crossCampus ? "Cross Campus" : (signUpMandatory ? "Sign Up Mandatory" : "Weekly");

                DiscoverEvent ev = new DiscoverEvent(
                        title, dateText, locationText, campusName, imageUrl, eventUrl, category, signUpMandatory, crossCampus
                );
                ev.setFeeText(feeText);
                events.add(ev);
            }
        } catch (Exception e) {
            System.out.println("Error fetching 2-week events from " + baseUrl + " for " + campusName + ": " + e.getMessage());
        }
        return events;
    }

    private boolean isSameCampus(String a, String b) {
        String normA = a.trim().equalsIgnoreCase("main") ? "university park" : a.trim().toLowerCase();
        String normB = b.trim().equalsIgnoreCase("main") ? "university park" : b.trim().toLowerCase();
        return normA.equals(normB);
    }

    private String getPortalBase(String campus) {
        return switch (campus.trim().toLowerCase()) {
            case "beaver" -> WEST_BASE;
            case "main", "university park" -> MAIN_BASE;
            default -> EAST_BASE;
        };
    }

    private String getBranchId(String campus) {
        return switch (campus.trim().toLowerCase()) {
            case "brandywine" -> "410040";
            case "abington" -> "409684";
            default -> "";
        };
    }

    private String extractFee(String description) {
        if (description == null || description.isBlank()) {
            return "Check Event Listing";
        }
        String cleanText = description.replaceAll("<[^>]*>", " ");
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\\$\\s?\\d+(?:\\.\\d{2})?")
                .matcher(cleanText);

        if (matcher.find()) {
            return matcher.group().replace(" ", "") + " Due";
        }
        if (cleanText.toLowerCase().contains("free")) {
            return "$0.00 (Free)";
        }
        return "See Listing for Fee";
    }

    private String formatEventDate(String isoDate) {
        try {
            return OffsetDateTime.parse(isoDate).format(DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a"));
        } catch (Exception e) {
            return isoDate.isEmpty() ? "Date TBA" : isoDate;
        }
    }

    private String str(Object obj) {
        return obj == null ? "" : obj.toString().trim();
    }
}
