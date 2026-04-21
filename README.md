# e-evuze Telemedicine Platform (Java)

`e-evuze` is a Java telemedicine project built with MVC architecture, role-based access, PostgreSQL CRUD operations, and multi-user socket communication.

## Features Mapped to Marking Guide

- Two user categories: `DOCTOR` and `PATIENT`.
- Login UI (Swing) with role selection and credential validation.
- PostgreSQL database integration with 4 tables:
  - `users`
  - `appointments`
  - `medical_records`
  - `consultation_messages`
- CRUD operations with role-based permissions:
  - Patients can create/cancel appointments and view their own records.
  - Doctors can view/update appointment status and create/delete medical records.
- Multi-user socket server with concurrent client handling using threads.
- MVC package structure:
  - `model`
  - `view`
  - `controller`
  - `dao`

## Project Structure

- `com.eevuze.telemedicine.Application`: Main GUI app entry point.
- `com.eevuze.telemedicine.socket.TelemedicineServer`: Socket server entry point.
- `com.eevuze.telemedicine.socket.TelemedicineClient`: CLI socket client entry point.

## Default Login Accounts

- Doctor: `doctor1` / `doctor123`
- Patient: `patient1` / `patient123`

## Exact Run Steps (PowerShell)

From:
`C:\Users\urban\OneDrive\Desktop\Java_project`

### 0) One-time setup check

1. Ensure PostgreSQL service is running.
2. Ensure database `E-evuze-java` exists.
3. Verify Java and Maven:
   - `java -version`
   - `mvn -version`

### 1) Build fresh

```powershell
mvn clean compile
```

Expected output includes: `BUILD SUCCESS`.

### 2) Start server (Terminal 1)

```powershell
mvn exec:java "-Dexec.mainClass=com.eevuze.telemedicine.socket.TelemedicineServer"
```

Expected output:
`e-evuze socket server running on port 9090`

### 3) Start client 1 (Terminal 2)

```powershell
mvn exec:java "-Dexec.mainClass=com.eevuze.telemedicine.socket.TelemedicineClient"
```

### 4) Start client 2 (Terminal 3)

```powershell
mvn exec:java "-Dexec.mainClass=com.eevuze.telemedicine.socket.TelemedicineClient"
```

### 5) Test socket messaging

In client 1:

```text
LOGIN doctor1
SEND patient1 Hello from doctor
```

In client 2:

```text
LOGIN patient1
SEND doctor1 Hello doctor
```

Expected:
- sender receives `SENT`
- receiver receives `MSG <sender>: <message>`

To exit any client:

```text
QUIT
```

## Test GUI + DB flow (same PostgreSQL database)

### 6) Run GUI app

```powershell
mvn exec:java "-Dexec.mainClass=com.eevuze.telemedicine.Application"
```

### 7) Login accounts

- Doctor: `doctor1` / `doctor123`
- Patient: `patient1` / `patient123`

### 8) Test checklist

- Patient logs in, books appointment (Doctor ID `1`), and views appointments.
- Doctor logs in, views appointments, and updates status (`APPROVED` / `COMPLETED`).
- Doctor adds a medical record for Patient ID `2`.
- Patient logs in and views own medical records.

## Socket Protocol

- `LOGIN <username>`
- `SEND <target_username> <message>`
- `QUIT`
