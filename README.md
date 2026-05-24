# Aspiration Academy — Parent-School Communication System

A Java desktop application built for managing communication between parents, teachers, and school administrators.

## Project Structure

```
Final/
├── ParentSchoolServer27836/   # RMI Server (Java + Hibernate + PostgreSQL)
├── ParentSchoolClient27836/   # Swing Desktop Client
├── activemq/                  # ActiveMQ broker for email notifications
├── docs/                      # Project requirements and instructions
└── .gitignore
```

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| UI | Java Swing + FlatLaf |
| ORM | Hibernate 4.3 |
| Database | PostgreSQL |
| Messaging | Apache ActiveMQ |
| Communication | Java RMI |
| Email | JavaMail (Gmail SMTP) |

## Features

- **Admin Portal** — Manage users (teachers, parents), students, and courses
- **Teacher Portal** — Mark daily attendance, manage transcripts and grades
- **Parent Portal** — View child's attendance history and academic transcripts
- **Email Notifications** — Welcome emails on account creation, absence alerts to parents
- **OTP Authentication** — Secure login with email-based OTP
- **PDF Transcripts** — Generate and export academic transcripts as PDF

## Setup & Installation

### Prerequisites
- Java JDK 8+
- PostgreSQL 14+
- Apache ActiveMQ 5.x
- NetBeans IDE (recommended)

### 1. Database
Create a PostgreSQL database named `Parent_School_System_db`.

### 2. Server Configuration
```bash
cd ParentSchoolServer27836/src
cp config.properties.example config.properties
# Edit config.properties with your DB credentials and email settings
```

### 3. Start ActiveMQ
```bash
cd activemq/apache-activemq-5.17.6/bin
activemq start
```

### 4. Run the Server
Open `ParentSchoolServer27836` in NetBeans and run the project.

### 5. Run the Client
Open `ParentSchoolClient27836` in NetBeans and run the project.

## Default Admin Account
The system requires an Admin account to be created directly in the database on first run.

## Notes
- `config.properties` is excluded from version control (contains credentials)
- Use `config.properties.example` as a template
