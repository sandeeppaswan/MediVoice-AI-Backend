MediVoice AI – Backend

MediVoice AI is a voice-based doctor appointment booking system. It allows patients to interact with an AI voice assistant to find doctors, check available appointment slots, and manage their appointments.

This repository contains the Spring Boot backend, REST APIs, MySQL database integration, and dashboard frontend.

Features

- Doctor management and doctor listing.
- Check doctor availability and appointment slots.
- Book doctor appointments.
- View appointments using a patient's phone number.
- Cancel and reschedule appointments.
- Complete appointments and manage appointment statuses.
- Automatic appointment expiry management.
- Appointment reminder service with MSG91 integration (mock mode supported).
- Dashboard frontend served by Spring Boot.
- Integration with a Python-based AI voice assistant.

Technologies Used

Technology| Purpose
Java 21| Backend programming
Spring Boot 4.2.0| Backend framework
Spring Data JPA| Database operations
Hibernate| ORM
MySQL| Database
Maven| Dependency management
Lombok| Reduce boilerplate code
Jakarta Validation| Input validation
Python| AI voice assistant integration
HTML, CSS, JavaScript| Dashboard frontend

Project Structure

medivoice-ai/
│
├── src/
│   └── main/
│       ├── java/com/medivoice/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── model/
│       │   ├── repository/
│       │   └── service/
│       │
│       └── resources/
│           ├── application.properties
│           └── static/
│               ├── index.html
│               ├── script.js
│               └── style.css
│
├── pom.xml
└── README.md

Requirements

Before running the project, install:

- Java JDK 21
- MySQL Server
- MySQL Workbench (optional)
- Maven
- IntelliJ IDEA or another Java IDE
- Python environment for the voice assistant integration

Database Setup

1. Start your MySQL server.
2. Create a database:

CREATE DATABASE medivoice;

3. Configure your MySQL username and password using environment variables.

The application uses Spring Data JPA and Hibernate to manage database tables.

Environment Variables

Configure these environment variables before starting the application:

Variable| Description
"DB_USERNAME"| MySQL username
"DB_PASSWORD"| MySQL password
"MSG91_AUTHKEY"| MSG91 authentication key
"MSG91_TEMPLATE_ID"| MSG91 SMS template ID
"VOICE_PYTHON_PATH"| Path to Python executable
"VOICE_SCRIPT_PATH"| Path to "voice_assistant.py"
"VOICE_PROJECT_PATH"| Python voice assistant project directory

Important: Never commit actual passwords, API keys, or private credentials to GitHub.

The project uses environment variable placeholders in "application.properties".

Run the Backend

Clone the repository:

git clone https://github.com/sandeeppaswan/MediVoice-AI-Backend.git

Open the project directory:

cd MediVoice-AI-Backend

Run the Spring Boot application:

mvn spring-boot:run

The backend will start at:

http://localhost:8080

Open the dashboard:

http://localhost:8080/

Make sure MySQL and the required environment variables are configured before starting the application.

API Endpoints

Base URL:

http://localhost:8080/api

Doctor APIs

Method| Endpoint| Description
GET| "/doctors"| Get all doctors
GET| "/doctors/{id}/slots?date=YYYY-MM-DD"| Check available slots for a doctor

Appointment APIs

Method| Endpoint| Description
POST| "/appointments"| Book an appointment
GET| "/appointments?phoneNumber={number}"| Get appointments by phone number
POST| "/appointments/{id}/cancel"| Cancel an appointment
POST| "/appointments/{id}/complete"| Complete an appointment

The appointment rescheduling API is also available. Refer to "AppointmentController.java" for its exact route and request format.

Voice Assistant APIs

The backend includes a voice assistant controller to start, stop, and check the status of the Python voice assistant.

Python AI Voice Assistant

The Python voice assistant is maintained in a separate repository:

"MediVoice AI – Voice Assistant" (https://github.com/sandeeppaswan/MediVoice-AI-Voice)

The Spring Boot backend communicates with the Python application to provide voice-based appointment booking functionality.

Future Improvements

- Cloud deployment.
- Improved authentication and authorization.
- Enhanced appointment notifications.
- Better voice interaction and conversation handling.
- Additional dashboard features.

Author

Sandeep Paswan

GitHub: "sandeeppaswan" (https://github.com/sandeeppaswan)

License

This project is currently available for educational and portfolio purposes.
