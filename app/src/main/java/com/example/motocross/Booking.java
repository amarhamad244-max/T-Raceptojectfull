package com.example.motocross;

// A service request made by a user
public class Booking {
    public String id = "";
    public String userId = "";
    public String userEmail = "";
    public String service = "";
    public String bike = "";
    public String date = "";
    public String note = "";
    public String status = "Pending";   // Pending, Accepted, Done, Rejected

    // Firebase needs an empty constructor
    public Booking() {}

    public Booking(String id, String userId, String userEmail, String service,
                   String bike, String date, String note, String status) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.service = service;
        this.bike = bike;
        this.date = date;
        this.note = note;
        this.status = status;
    }
}
