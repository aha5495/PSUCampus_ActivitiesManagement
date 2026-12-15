package com.example.ActivitiesDB_PennStateCampus.Controller;

import com.example.ActivitiesDB_PennStateCampus.Model.*;
import com.example.ActivitiesDB_PennStateCampus.Repository.AdministratorRepo.Administrator_Repository;
import com.example.ActivitiesDB_PennStateCampus.Repository.QRCode_Repo.QRCode_Encrypt;
import com.example.ActivitiesDB_PennStateCampus.Repository.UserRepo.UserRepository;
import com.example.ActivitiesDB_PennStateCampus.Model.QRCode;
import com.example.ActivitiesDB_PennStateCampus.Service.DiscoverEastEventService;
import jakarta.persistence.Transient;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.YearMonth;

@Controller
public class CampusApplicationController {
    //November 30:Removing newEntity for the purpose of single,unique threads;
    private static final String PENDING_SIGNUP_PERSON = "pendingSignupPerson";
    @Autowired
    private UserRepository customer_Repo; // Automatically talks to PostgreSQL!
    @Autowired
    private Administrator_Repository adminRepository;
    private String curPage;
    //November 7:We need to add the QRCode and the number expected;
    private QRCode finalizedQR;
    @Autowired
    private SiteConnector connection;
    @Transient
    private int authVal;
    @Autowired
    private DiscoverEastEventService discoverEastEventService;
    @Autowired
    private com.example.ActivitiesDB_PennStateCampus.Repository.EventRepo.EventRegistrationRepository registrationRepo;
    @GetMapping("/")
    public String homepage(HttpSession session, Model model) {
        Object loggedInUser = session.getAttribute("loggedInUsername");

        if (loggedInUser != null) {
            model.addAttribute("loggedInUser", loggedInUser.toString());
            model.addAttribute("collegeCampus", session.getAttribute("collegeCampus"));
            return "UserBase"; // Shown when user is signed up or logged in
        }

        model.addAttribute("message", "Welcome to the Penn State Campus Activities Website!");
        return "Base"; // Shown when user is not signed in
    }

    @GetMapping("/signUp")
    public String signUp(Model model){
        model.addAttribute("currentYear", LocalDate.now().getYear());
        return "SignUp";
    }
    //Helper function: We use authentication logic to classify what type of Person is signing into the system;
    public Person classifyUser(@RequestParam String firstName,
                               @RequestParam String middleName,
                               @RequestParam String lastName,
                               @RequestParam String collegeCampus,
                               @RequestParam String username_inp,
                               @RequestParam String password_inp,
                               @RequestParam int month_num,
                               @RequestParam int day_num,
                               @RequestParam int year_num,
                               @RequestParam long cardNumber,
                               @RequestParam int CardCVV,
                               @RequestParam String cardCompanyName,
                               @RequestParam int m,
                               @RequestParam int y){
        Birthday userBirthday = new Birthday(month_num, day_num, year_num);

        LocalDate birthday = LocalDate.of(year_num, month_num, day_num);
        LocalDate today = LocalDate.now();
        int age = Period.between(birthday, today).getYears();

        Credentials userCreds = new Credentials(username_inp, password_inp);
        Birthday cardExpiry = new Birthday(m, y);
        CreditCard userCard = new CreditCard(cardNumber, cardExpiry, CardCVV, cardCompanyName);

        if(age < 17){
            System.out.println("The student is not a Penn State Student, denied access");
            return null;
        }

        if (age <= 24) {
            return new Student(firstName, middleName, lastName, userBirthday, collegeCampus, userCreds, userCard);
        }

        return new Professor(firstName, middleName, lastName, userBirthday, collegeCampus, userCreds, userCard);
    }
    public boolean userExistsatPSU(String userEmail,String firstName,String lastName){
        return connection.verifyUserExistence(userEmail,firstName,lastName,3000);
    }
    // Helper method used by StudentConfirm, ProfessorConfirm, and guest /discoverPenn
    private void populateDiscoverModel(Model model, String campus) {
        String selectedCampus = (campus == null || campus.isBlank()) ? "Brandywine" : campus.trim();

        model.addAttribute("collegeCampus", selectedCampus);
        model.addAttribute("weeklyEvents", discoverEastEventService.getWeeklyEventsForCampus(selectedCampus));
        model.addAttribute("mandatoryEvents", discoverEastEventService.getSignUpMandatoryEvents(selectedCampus));
        model.addAttribute("crossCampusEvents", discoverEastEventService.getCrossCampusEvents(selectedCampus));
    }
    //October 14:We need another method before we unlock the personal details,to validate a user's basic information;
    @PostMapping("/BasicDetails")
    public String validateBasics(Model model,
                                 HttpSession session,
                                 @RequestParam String firstName,
                                 @RequestParam String middleName,
                                 @RequestParam String lastName,
                                 @RequestParam String collegeCampus,
                                 @RequestParam String username_inp,
                                 @RequestParam String password_inp,
                                 @RequestParam int month_num,
                                 @RequestParam int day_num,
                                 @RequestParam int year_num,
                                 @RequestParam long cardNumber,
                                 @RequestParam int CardCVV,
                                 @RequestParam String cardCompanyName,
                                 @RequestParam int m,
                                 @RequestParam int y){
        Person realUser=classifyUser(firstName,middleName,lastName,collegeCampus,username_inp,password_inp,month_num,day_num,year_num,cardNumber,CardCVV,cardCompanyName,m,y);
        //This section is where we will proceed if the user conforms to the rules/letters or they get blocked;
        String fullName;
        String page;
        if(middleName.isBlank()){
            fullName = (firstName + " " + lastName).replaceAll("\\s+", " ").trim();
        }
        else{
            fullName = (firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim();
        }
        boolean existsInDirectory = userExistsatPSU(username_inp, firstName, lastName);
        if(realUser == null){
            //The user gets sent back to the homepage and we show a popup error to indicate user cannot sign up;
            page="redirect:/?error=underage";
        }
        else if(!existsInDirectory){
            model.addAttribute("errorMessage", "User could not be verified in the directory. Please check your username/name.");
            page="SignUp";
        }
        else{
            session.setAttribute(PENDING_SIGNUP_PERSON, realUser);

            int credentialHash = realUser.getUserCredentials().getUsername().hashCode();

            model.addAttribute("message", "Basic details verified. Please continue to advanced details.");
            model.addAttribute("trackingKey", credentialHash);
            page = proceedToAdvancedDetails(realUser, model);
        }
        return page;
    }
    //Need a function in order to check the credit card's validity and if the user entered in the correct information;
    public boolean validateCreditCard(@ModelAttribute("Person") Person user) {
        if (user == null || user.getUserCard() == null) {
            return false;
        }

        CreditCard card = user.getUserCard();
        Birthday expiry = card.getCardExpiryDate();
        String company = card.getCardCompanyName() != null
                ? card.getCardCompanyName().trim().toLowerCase()
                : "";

        // 1. Validate Card Number (Luhn check + network prefix)
        String cardNumStr = String.valueOf(card.getCardNumber());
        if (!isValidCardNumber(cardNumStr) || !matchesCompanyPrefix(cardNumStr, company)) {
            return false;
        }

        // 2. Validate Expiration Date
        if (expiry == null || !isValidExpiration(expiry.getMonth(), expiry.getYear())) {
            return false;
        }

        // 3. Validate CVV length (4 digits for Amex, 3 digits for others)
        // Note: Storing CVV as an int drops leading zeros (e.g., 042 becomes 42)
        int cvv = card.getCVV();
        boolean isAmex = company.equals("amex") || company.equals("american express");
        if (isAmex) {
            if (cvv < 0 || cvv > 9999) return false;
        } else {
            if (cvv < 0 || cvv > 999) return false;
        }

        return true;
    }

    // Helper 1: Luhn Algorithm
    private boolean isValidCardNumber(String number) {
        if (number == null || !number.matches("\\d{13,19}")) {
            return false;
        }

        int sum = 0;
        boolean shouldDouble = false;

        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = number.charAt(i) - '0';

            if (shouldDouble) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            shouldDouble = !shouldDouble;
        }
        return (sum % 10) == 0;
    }

    // Helper 2: Check Expiration Date
    private boolean isValidExpiration(int month, int year) {
        if (month < 1 || month > 12) {
            return false;
        }
        // Convert 2-digit year (e.g., 27) to 4-digit year (2027) if needed
        int fullYear = (year < 100) ? 2000 + year : year;

        YearMonth cardExpiry = YearMonth.of(fullYear, month);
        return !cardExpiry.isBefore(YearMonth.now());
    }

    // Helper 3: Match Card Prefix with Selected Company
    private boolean matchesCompanyPrefix(String number, String company) {
        return switch (company) {
            case "visa" -> number.startsWith("4");
            case "mastercard" -> number.matches("^5[1-5].*") || number.matches("^2[2-7].*");
            case "amex", "american express" -> number.startsWith("34") || number.startsWith("37");
            case "discover" -> number.startsWith("6011") || number.startsWith("65");
            default -> false;
        };
    }
    public String proceedToAdvancedDetails(Person newEntity,Model model){
        model.addAttribute("currentYear", LocalDate.now().getYear());
        String nextPage="";
        if(newEntity instanceof Student){
            nextPage="AdvDetails_Student";
        }
        else if(newEntity instanceof Professor){
            nextPage="AdvDetails_Professor";
        }
        return nextPage;
    }
    @PostMapping("/StudentAdvancedDetails")
    public String StudentConfirm(Model model,
                                HttpSession session,
                                @ModelAttribute("Student") Student student,
                                @RequestParam Integer gM,
                                @RequestParam Integer gY,
                                @RequestParam(name="num_CGPA") double num_CGPA,
                                @RequestParam(name="collegeYr") String collegeYr,
                                @RequestParam(name="major") String major,
                                @RequestParam Integer startDate_month,
                                @RequestParam Integer startDate_year
                                ) {
        Person pendingPerson = (Person) session.getAttribute(PENDING_SIGNUP_PERSON);

        if (!(pendingPerson instanceof Student)) {
            model.addAttribute("errorMessage", "Your signup session expired or is invalid. Please start again.");
            return "SignUp";
        }
        Birthday startDate = new Birthday(startDate_month, startDate_year);
        Birthday gradDate = new Birthday(gM, gY);
        //November 30 Workaround: Because we already know the type of user, we are going to confirm for each type;
        Student completedStudent = new Student(
                pendingPerson.getFirstName(),
                pendingPerson.getMiddleName(),
                pendingPerson.getLastName(),
                pendingPerson.getUserBirth(),
                pendingPerson.getCollegeCampus(),
                pendingPerson.getUserCredentials(),
                pendingPerson.getUserCard(),
                collegeYr,
                major,
                startDate,
                gradDate,
                num_CGPA
        );
        //December 9 Note:Our college startMonth/Year issue was resolved as because the variables were individual, it required an individual form group for both month and date;
        saveStudentDetails(completedStudent,startDate,collegeYr,gradDate,num_CGPA,major,null);
        completedStudent.calculateCharge(); // Safely sets the totalCharge property internally
        // 4. Save directly into PostgreSQL via JPA Hibernate
        customer_Repo.save(completedStudent);
        session.setAttribute("collegeCampus", completedStudent.getCollegeCampus());
        session.setAttribute("loggedInUsername", completedStudent.getUserCredentials().getUsername());
        session.setAttribute("loggedInUserObj", completedStudent);
        session.removeAttribute(PENDING_SIGNUP_PERSON);
        model.addAttribute("Success", "Thank you for signing up " + completedStudent.getUserCredentials().getUsername() + "! You have been added to the backend PostgreSQL database as a Student.");
        populateDiscoverModel(model, completedStudent.getCollegeCampus());
        return "DiscoverPenn";
    }
    public String saveStudentDetails(Student student,
                                     Birthday startingTerm,
                                     String collegeYear,
                                     Birthday gradTerm,
                                     double cumGpa,
                                     String major,
                                     String minor) {
        student.setAdmissionDate(startingTerm);
        student.setCollegeYear(collegeYear);
        student.setGraduationDate(gradTerm);
        student.set_CGPA(cumGpa);
        student.setStudentMajor(major);
        // parse startingTerm into admissionDate...
        student.calculateCharge();
        return "Finished";
    }
    @PostMapping("/FacultyAdvancedDetails")
    public String ProfessorConfirm(Model model,
                                   HttpSession session,
                                   @RequestParam() Integer startDate_month,
                                   @RequestParam() Integer startDate_year,
                                   @RequestParam(required = false) String title,
                                   @RequestParam(required = false) String area_of_Expertise,
                                   @RequestParam(required = false) String department,
                                   @RequestParam(required = false) String officeLocation,
                                   @RequestParam(required = false) Boolean tenure){

        Person pendingPerson = (Person) session.getAttribute("pendingSignupPerson");

        if (!(pendingPerson instanceof Professor)) {
            model.addAttribute("errorMessage", "Your signup session expired or is invalid. Please start again.");
            return "SignUp";
        }

        Birthday starWorkOn = new Birthday(startDate_month, startDate_year);

        Professor completedProfessor = new Professor(
                pendingPerson.getFirstName(),
                pendingPerson.getMiddleName(),
                pendingPerson.getLastName(),
                pendingPerson.getUserBirth(),
                pendingPerson.getCollegeCampus(),
                pendingPerson.getUserCredentials(),
                pendingPerson.getUserCard()
        );

        saveFacultyDetails(completedProfessor, title, department, officeLocation, area_of_Expertise, Boolean.TRUE.equals(tenure), starWorkOn);
        completedProfessor.calculateCharge();

        customer_Repo.save(completedProfessor);
        session.setAttribute("collegeCampus", completedProfessor.getCollegeCampus());
        session.removeAttribute("pendingSignupPerson");
        session.setAttribute("loggedInUsername", completedProfessor.getUserCredentials().getUsername());
        session.setAttribute("loggedInUserObj", completedProfessor);
        model.addAttribute("Success", "Thank you for signing up " + completedProfessor.getUserCredentials().getUsername() + "! You have been added to the backend PostgreSQL database as a Professor.");
        populateDiscoverModel(model, completedProfessor.getCollegeCampus());
        return "DiscoverPenn";
    }
    //Save Faculty Details after the advanced Details proceed is clicked--think this as the processing of input; Correlate to JavaFX edit function;
    public String saveFacultyDetails(@ModelAttribute("professor") Professor professor,
                                     @RequestParam("title") String title,
                                     @RequestParam("area_of_Expertise") String area_of_Expertise,
                                     @RequestParam("officeLocation") String officeLocation,
                                     @RequestParam("department") String department,
                                     @RequestParam("tenure") boolean tenure,
                                     @RequestParam("startDate") Birthday startWorkOn){
        professor.setTitle(title);
        professor.setArea_of_Expertise(area_of_Expertise);
        professor.setOfficeLocation(officeLocation);
        professor.setDepartment(department);
        professor.setTenured(tenure);
        professor.setStartDate(startWorkOn,startWorkOn.getMonth(),startWorkOn.getYear());
        professor.calculateCharge();
        return "Finished";
    }
    @GetMapping("/UserProfile")
    public String viewUserProfile(HttpSession session, Model model) {
        Object loggedInUser = session.getAttribute("loggedInUsername");
        if (loggedInUser == null) {
            return "redirect:/discoverPenn";
        }

        String username = loggedInUser.toString();
        Object userObj = session.getAttribute("loggedInUserObj");
        Object campusObj = session.getAttribute("collegeCampus");

        String role = (userObj != null) ? userObj.getClass().getSimpleName() : "Penn State Member";
        String campus = (campusObj != null) ? campusObj.toString() : "University Park";
        String joinedDate = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"));

        model.addAttribute("username", username);
        model.addAttribute("role", role);
        model.addAttribute("collegeCampus", campus);
        model.addAttribute("joinedDate", joinedDate);
        model.addAttribute("registrations", registrationRepo.findByUsername(username));

        return "UserProfile";
    }
    @GetMapping("/login")
    public String login() {
        return "Login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username_inp,
                               @RequestParam String password_inp,
                               HttpSession session,
                               Model model) {
        String cleanInput = username_inp.trim().toLowerCase().replaceAll("@psu\\.edu$", "");

        Person matchedUser = customer_Repo.findAll().stream()
                .filter(p -> p.getUserCredentials() != null)
                .filter(p -> {
                    String storedUser = p.getUserCredentials().getUsername().trim().toLowerCase().replaceAll("@psu\\.edu$", "");
                    String storedPass = p.getUserCredentials().getPassword();
                    return storedUser.equals(cleanInput) && storedPass.equals(password_inp);
                })
                .findFirst()
                .orElse(null);

        if (matchedUser == null) {
            model.addAttribute("errorMessage", "Invalid PSU username or password. Please try again.");
            return "Login";
        }

        // Activate session state across Base.html, DiscoverPenn.html, and UserProfile.html
        session.setAttribute("loggedInUsername", matchedUser.getUserCredentials().getUsername());
        session.setAttribute("loggedInUserObj", matchedUser);
        session.setAttribute("collegeCampus", matchedUser.getCollegeCampus());

        return "redirect:/DiscoverPenn";
    }

    @GetMapping("/administrator")
    public String administratorSignUp(){
        return "AdminLogin";
    }
    //Helper functions used to follow professional Modularity principles;
    public void generateFinalQRCode(){
        //Implementing the basic QR Code class mechanisms here;
        boolean didEncrypt=false;
        String qrCodeWrapper="images/QuickResponse_Code.png";
        String dataQR="";
        LocalTime timeEncrypt= LocalTime.now();
        QRCode firstQR=new QRCode(qrCodeWrapper,dataQR,timeEncrypt,didEncrypt);
        firstQR.setQRCodeBody(qrCodeWrapper);
        firstQR.setQRData(dataQR);
        firstQR.setTimeEncrypted(timeEncrypt);
        firstQR.setEncrypted(didEncrypt);

        //Encryption should be worked though here;
        QRCode_Encrypt encPhase=firstQR.Encrypt_Data();
        didEncrypt=true;
        firstQR.setEncrypted(didEncrypt);
    }
    //To save time on our project, we will make it so that the Administrator clicks on the QRCode and gets sent an email about the QRCode(Int) instead of via phone;
    public String popupPage(Model model){
        model.addAttribute("User clicked on the QRCode image");
        //QRCode mechanics because one will be created in this stage;
        curPage = "Popup_page";
        return curPage;
    }
    //We made the getMapping the exact same action because this process occurs squarely when the page is generated;
    public void send_authenticateReq(Model model,@RequestParam String username_inp,@RequestParam String curPage){
        //We should check the conidtional using a try-catch to verify if it is exactly on the page needed;
        if(curPage.equals("Popup_page")){
            model.addAttribute("We sent a QRCode number to the user {}",username_inp);
        }
        else{
            throw new IllegalStateException("This site cannot proceed with sending you the QRCode because you are not in the correct page to recieve a confirmation");
        }
    }
    //December 10:Payment Generation for the setup to be done here;
    public void verify_CreditCard(Model model,
                                  @ModelAttribute("Person") Person curUser,
                                  @RequestParam int month_num,
                                  @RequestParam int day_num,
                                  @RequestParam int year_num,
                                  @RequestParam long cardNumber,
                                  @RequestParam int CardCVV,
                                  @RequestParam String cardCompanyName){
        Birthday cardExpiryDate=new Birthday(month_num,day_num,year_num);
        CreditCard userCard=new CreditCard(cardNumber,cardExpiryDate,CardCVV,cardCompanyName);
        //Engineering section:Use 3rd party site to verify the validity of the User's Credit card;
    }
    //November 6 Fix:We split both functions as non-annotated because when we attempted to use the same @GetMapping, it crashed and we cannot have the same @GetMapping for 2 functions.
    @GetMapping("/clickedQR")
    public void QRCode_sending(Model model,@RequestParam String username_inp,@RequestParam String curPage){
        popupPage(model);
        send_authenticateReq(model,username_inp,curPage);
    }
    //We need to have a button for verifying that the Administrator put the correct number; Also one to proceed to the next page;
    public boolean confirm_QRCodeVal(Model model,@RequestParam int authVal,@RequestParam int decryptedValue){
        boolean correctCode=false;
        if(authVal==decryptedValue){
            System.out.println("QRCode number matches the decrypted Value!!");
            correctCode=true;
        }
        else{
            correctCode=false;
            System.out.println("Inconsistent QRCode results! Please type the correct code that was sent to you on email");
        }
        return correctCode;
    }
    @PostMapping("/proceed2Monitoring")
    public String Administrator_page(Model model,
                                     @RequestParam(required = true) String username_inp,
                                     @RequestParam(required = true) String password_inp,
                                     @RequestParam(required = true) int decryptedValue,
                                     @RequestParam(required = true) int authVal){
        boolean userConsistent=confirm_QRCodeVal(model,authVal,decryptedValue);
        Credentials adminCreds=new Credentials(username_inp,password_inp);
        Admin laAdmin=new Admin(adminCreds,authVal);
        //Cases that can occur if an administrator signs in;
        try{
            //Edge case here: This can be done as either the Adminstrator is physically signed in, or it is their first time loggin in;
            curPage="AdminCenter";
        }
        catch(Exception e){
            curPage="AdminLogin";
        }
        return curPage;
    }
    //Edge case:What if our user does not want to sign up and just wants to pay as a guest?
    @GetMapping({"/plainDiscoverPenn", "/entityDiscoverPenn"})
    public String discoverPenn(@RequestParam(required = false) String campus,
                               HttpSession session,
                               Model model) {
        // 1. Use URL ?campus=... if explicitly passed
        // 2. Otherwise use the signed-in user's campus stored in HttpSession
        // 3. Only fall back to "Brandywine" for logged-out guests
        String activeCampus = campus;
        if (activeCampus == null || activeCampus.isBlank()) {
            Object sessionCampus = session.getAttribute("collegeCampus");
            activeCampus = (sessionCampus != null) ? sessionCampus.toString() : "Brandywine";
        }
        populateDiscoverModel(model, activeCampus);
        return "DiscoverPenn";
    }
    @GetMapping("/entityDiscoverPenn")
    public String userConfirmDiscoverPenn(@RequestParam(defaultValue = "Brandywine") String campus, Model model){
        populateDiscoverModel(model, campus);
        return "DiscoverPenn";
    }
    @GetMapping("/info")
    public String aboutApp(){
        return "appInfo";
    }
    @GetMapping("/credits")
    public String credits(){
        return "credits";
    }
    public String goBack(){
        return "redirect:/";
    }
}
