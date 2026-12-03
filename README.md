# 3musketeers
SOEN 342 Project

## Team Members and Roles
- **Azmi-Salah Bousedra** (ID: 40316065), Team Lead
- **Tarek Al-Khen** (ID: 40272705)
- **Gianluca Marino** (ID: 40297326)
  
## Critical Use Cases

| ID | Use Case |
|---|---|
| UC-01 | Book Appointment |
| UC-02 | Reschedule Appointment |
| UC-03 | Cancel Appointment |
| UC-04 | Confirm Appointment |
| UC-05 | Register Patient |
| UC-09 | Authenticate User |
| UC-20 | Search Availability |
| UC-21 | Create Availability |
| UC-22 | Import Data from CSV |
| UC-23 | Export Availabilities to CSV|
| UC-24 | Add Patient to Waiting List |
| UC-25 | Identify Eligible Waitlisted Patients |
| UC-26 | Offer Appointment to Waitlisted Patient |
| UC-29 | Allocate Resources |
| UC-31 | Export Appointments to iCalendar (.ics) |

## Non-Critical Use Cases

| ID | Use Case |
|---|---|
| UC-10 | Search Patient by RAMQ or Private Insurance |
| UC-11 | View Patient Medical Record |
| UC-12 | View Appointment Schedule |
| UC-13 | View Payment History |
| UC-14 | View Clinic Locations |
| UC-15 | View Patient Information |
| UC-16 | Edit Patient Information |
| UC-17 | View Appointment History |
| UC-18 | View Invoice |
| UC-19 | Search Patient by Name |
| UC-27 | Remove Patient from Waiting List |
| UC-28 | Change Waiting List Priority |
| UC-30 | Close Appointment |

## How to run 
Needs JDK 25. The libraries (iCal4j, SQLite JDBC) come from `app/build.gradle`.

- VS Code (Extension Pack for Java): open the repo, let it import the Gradle project, then run
  ./3musketeers/app/src/appointmenttracking/Main.java
- Or from the `app` folder with Gradle installed: `gradle run`

The database (`app/data/clinic.db`) is created on the first run. Start with option 4 to import
`availabilities.csv`, otherwise there are no professionals to book with.
