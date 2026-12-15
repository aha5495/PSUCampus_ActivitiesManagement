package com.example.ActivitiesDB_PennStateCampus.Controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class SiteConnector {
    //November 15 Session:We removed this code to practice building connections hands-on;
    private static final int DEFAULT_TIMEOUT_MS= 5000;
    //Tested by breaking the variables into a "final" initialization, they did not work because final values come with an explicit declaration;
    private String fullName;
    private int timeoutMillis;
    private int TimeoutLimit;
    // November 25:Deleted directory API and replaced it with the SEARCH_API--Need a sophisticated directory API!;
    private static final String SEARCH_API = "https://search-service.k8s.psu.edu/search-service/resources/people";
    private final ObjectMapper mapper = new ObjectMapper();
    //First step of this portion is to create a Uniform Response Indentifier because it is what makes our String directory dynamic,not static;
    public URL createURL(URI siteURI){
        URL siteDest;
        //Edge case:Testing how well we recall how to go about creating URL;
        if(siteURI==null){
            throw new IllegalArgumentException("The URI is null and thus,cannot be identified");
        }
        try{
            siteDest=siteURI.toURL();
            System.out.println("The site was successfully converted into a URL");
        }
        catch(Exception e){
            siteDest=null;
            throw new IllegalArgumentException(Exception.class.getName()+" : "+e.getMessage());
        }
        return siteDest;
    }
    //November 21: We are going to set the timeout limits to ensure an expired grace period doesn't erroneously work;
    public void setTimeoutMills(int timeoutMillis,int TimeoutLimit){
        TimeoutLimit=(timeoutMillis > 0) ? timeoutMillis : DEFAULT_TIMEOUT_MS;
        this.TimeoutLimit=TimeoutLimit;
    }
    public final int getTimeout(){
        return this.TimeoutLimit;
    }
    //Challenge Later:Find out how to generate fullName instead of split!
    public void generateFullName(String firstName,String middleName,String lastName){
        String fullName=" ";
        if(middleName.isBlank()){
            fullName=firstName+" "+lastName;
        }
        else{
            fullName=firstName+" "+middleName+" "+lastName;
        }
        this.fullName=fullName;
    }
    public String getFullName(){
        return this.fullName;
    }
    //We are breaking up our AI-generated code into portions to test/break the system;
    private boolean processOutcome(String userId, String firstName, String lastName, int timeout) {
        String id = cleanId(userId);
        URI uri = URI.create(SEARCH_API + "?text=" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "&size=10");
        createURL(uri);
        @Valid
        HttpClient client = HttpClient.newBuilder().
                connectTimeout(Duration.ofMillis(getTimeout())).
                //What happens when we initialize followRedirects with Always vs Never,etc?
                followRedirects(HttpClient.Redirect.ALWAYS).
                build();
        @Valid
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofMillis(timeout))
                .header("Accept", "application/json")
                .header("User-Agent", "PennStateActivitiesApp/1.0")
                .GET()
                .build();
        HttpResponse<String> response = null;
        boolean validity=false;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Directory returned status: " + response.statusCode());
                return false;
            }
            //Effectively reads the response contents to verify if successfully;
            JsonNode root = mapper.readTree(response.body());
            boolean found = matchesPerson(root, id, firstName, lastName);
            System.out.println(found ? "User verified in the directory."
                    : "User was not found in the directory.");
            validity=true;
            return found;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            validity=false;
        } catch (Exception e) {
            // Timeouts, network errors and bad JSON all count as "could not verify";
            System.out.println("Directory lookup failed: " + e.getMessage());
            errorNotify(response, e); //Pinpoint the source of the error so users understand what is going on;
            validity=false;
        }
        return validity;
    }
    public void errorNotify(HttpResponse<String> transmit,Exception e){
        //November 22:We have to ensure that this function is entirely dedicated to failures;
        switch (e){
            //Case 1: A timeout error that took too long;
            case HttpTimeoutException timeoutException->
                throw new RuntimeException("The connection timed out", timeoutException);
            case IOException ioException ->
                throw new RuntimeException("Input-output error occurred with " + transmit + "; cannot proceed with confirmation.", e);
            //Case 3: What if a user clicks the button more than one time, or a duplicate request!
            case IllegalStateException illegalStateException ->
                throw new IllegalStateException("Duplicate request detected; cannot process duplicate requests.", e);
            default ->
                    throw new RuntimeException("Unexpected error occurred; cannot proceed with confirmation.", e);
        }
    }
    //Task 2-4:We will build the verification as well as the secondary helpers that help generate this code;
    public boolean verifyUserExistence(String userId, String firstName, String lastName, int timeoutMillis) {
        if (isBlank(userId) || isBlank(firstName) || isBlank(lastName)) {
            System.out.println("Cannot verify the user because one or more components is missing!");
            return false;
        }
        setTimeoutMills(timeoutMillis,TimeoutLimit);
        return processOutcome(userId, firstName, lastName, timeoutMillis);
    }
    // Finds ONE person object whose own fields contain the exact user ID, then checks
    // that the same person's data contains the first and last name;
    private boolean matchesPerson(JsonNode node, String id, String first, String last) {
        if (node.isObject()) {
            boolean hasId = false;
            /// JSON child is an individual field in the real page;
            for (JsonNode child : node) {
                if (child.isTextual() && cleanId(child.asText()).equals(id)) {
                    hasId = true;
                    break;
                }
            }
            if (hasId) {
                String text = flatten(node).toLowerCase();
                if (text.contains(first.trim().toLowerCase())
                        && text.contains(last.trim().toLowerCase())) {
                    return true;
                }
            }
        }
        for (JsonNode child : node) {
            if (matchesPerson(child, id, first, last)) {
                return true;
            }
        }
        return false;
    }

    // Joins every value inside a JSON node into one searchable string;
    private String flatten(JsonNode node) {
        if (node.isValueNode()) {
            return node.asText() + " ";
        }
        StringBuilder sb = new StringBuilder();
        for (JsonNode child : node) {
            sb.append(flatten(child));
        }
        return sb.toString();
    }

    // Strictly accounts only for the username than the whole email!!
    private String cleanId(String raw) {
        return raw.trim().toLowerCase().replaceAll("@psu\\.edu$", "");
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
