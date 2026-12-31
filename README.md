# Ride Booking System

## Project Overview
The Ride Booking System is a Java Swing desktop application developed using the Java Collections Framework. It manages riders, drivers, and rides, calculates fares, and displays live records in an interactive desktop UI.

## Objectives
- Register riders and add drivers with unique IDs.
- Book rides and check driver availability.
- Calculate fares in real time from distance and vehicle type.
- Cancel rides and view all records in live tables with summary stats.

## Technologies Used
- Java (JDK Swing Desktop GUI)
- Java Collections Framework:
  - `ArrayList`
  - `HashMap`
  - `HashSet`
  - `LinkedHashMap`

## Project Structure
```text
Ride booking system/
│
├── RideBookingSystem.java   # Swing desktop GUI and main entry point
├── BookingService.java      # Domain models, collections, and booking logic
├── out/                     # Compiled .class output directory (generated)
├── README.md
└── .gitignore
```

## Collections Used

| Collection | Purpose |
|---|---|
| `ArrayList` | Stores riders, drivers, and rides in order |
| `HashMap` | Finds riders and drivers by ID |
| `HashSet` | Prevents duplicate ride IDs |
| `LinkedHashMap` | Stores rides by ID in insertion order |

## Features
1. **Register Rider** — Add riders with unique IDs, names, and phone numbers.
2. **Add Driver** — Add drivers with Bike, Auto, or Car vehicle types.
3. **Book Ride** — Select a rider and available driver, preview estimated fare live, and book a ride.
4. **Cancel Ride** — Cancel by Ride ID or directly from the Rides table, restoring driver availability.
5. **View All Records** — Inspect live tables for Rides, Drivers, and Riders alongside summary KPI cards.
6. **Load Sample Data / Exit** — Quickly populate sample records or exit the application.

Fare per km: Bike Rs.10, Auto Rs.15, Car Rs.20.

## How to Run

### Step 1: Open the project folder in VS Code or a terminal.

### Step 2: Compile the Java files into `out/`.

```bash
javac -d out RideBookingSystem.java
```

### Step 3: Run the application.

```bash
java -cp out RideBookingSystem
```

## Sample Scenario
Click **Load Sample Data** (or manually register rider `101`, add driver `201` with `Car`, and book ride `301` for `10` km):

```text
Ride #301 booked successfully. Total Fare: Rs.200.0
```

## Conclusion
This project demonstrates how the Java Collections Framework can power a desktop Java Swing application to store, search, validate, and update ride booking records.
