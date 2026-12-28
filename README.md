# PSUCampus_ActivitiesManagement

README

PSUCampus_ActivitiesManagement is a web application designed to streamline event registration/payment for both casual and mandatory sign-up events. In college, we end up waiting in line for a long time to pay and register which can sometimes lead to client dissatisfaction if they desperately wanted to attend and couldn't sign up/pay. 

I built this project to gain hands-on, practical experience of how multi-tier software works in the real world, and I used Spring Boot and Java to build the architecture and business logic, while HTML, Thymeleaf, and Javascript were used to build the frontend of the application.

Technologies Used:

Backend: Java(foundational classes,such as the Person, Event, Address), Spring Boot(advanced Business logic, like the Repository,Service,and Controller for certain entities), Spring Data JPA(Data perisistence and security, such as preventing a user who is not a Penn State member);

Frontend:HTML(used to create the frontend of the pages),Javascript(action methods to randomly generate backend pics when methods were not implemented into the controller),Thymeleaf(the template for HTML).

Database:PostGRE SQL(We used this Relational schema for users, campus events, and payment/registration records)


Architecture & Key Features

• Layered Design: Separates web routing (Controllers), business rules (Services), and database persistence (Repositories) to mirror production-grade enterprise applications.

• Relational Data Persistence: Uses PostgreSQL with Spring Data JPA to enforce data integrity across student profiles, event capacities, and transaction states.

• Streamlined Event Registration: Enables students to browse campus activities, complete payment workflows, and register digitally—eliminating manual check-in lines.
