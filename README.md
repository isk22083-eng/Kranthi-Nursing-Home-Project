# Kranthi Nursing Home Website

A hospital management website developed for Kranthi Nursing Home, Addanki, Andhra Pradesh.

## Technologies Used

- Java 17
- Java Servlets
- Apache Tomcat 10.1
- MySQL
- JDBC
- HTML5
- CSS3
- JavaScript
- Maven

## Main Features

### Patient Features
- Patient registration
- Secure patient login
- Patient dashboard
- Appointment booking
- Appointment history
- Appointment cancellation
- Patient logout

### Admin Features
- Admin login
- Admin dashboard
- View appointments
- Approve appointments
- Reject appointments
- Admin logout

## Project Structure

- src/main/java - Java source code
- src/main/webapp - Website frontend
- src/main/webapp/css - Stylesheets
- src/main/webapp/js - JavaScript
- src/main/webapp/WEB-INF - Web configuration
- database-backup - Database backups

## Database

Database name: kranthi_nursing_home

Tables:
- admins
- patients
- appointments

## Database Configuration

The application reads its database password from:

KRANTHI_DB_PASSWORD

Configure this environment variable before starting Tomcat.

## Build Project

Run:

mvn clean package

## Deployment

Deploy the generated WAR file from:

target/KranthiNursingHome.war

to Apache Tomcat 10.1.

## Local Website URL

http://localhost:8080/KranthiNursingHome/

## Backup

Run backup_database.bat to create a timestamped MySQL database backup.

## Project Status

Backend development: Completed

Patient functionality: Tested

Admin functionality: Tested

Database backup: Tested

Frontend development: Ongoing