package com.hermosas.app.models;

public class Reservation {
    private int id;
    private int userId;
    private String customerName;
    private String contactNumber;
    private String email;
    private String eventType;
    private String eventDate;
    private String eventTime;
    private String packageType;
    private int numberOfGuests;
    private String notes;
    private String status;
    private String createdAt;
    private int packagePrice;
    private int extensionHours;
    private int totalAmount;

    public Reservation(int id, int userId, String customerName, String contactNumber, String email,
                       String eventType, String eventDate, String eventTime, String packageType,
                       int numberOfGuests, String notes, String status, String createdAt,
                       int packagePrice, int extensionHours, int totalAmount) {
        this.id = id;
        this.userId = userId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.eventType = eventType;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.packageType = packageType;
        this.numberOfGuests = numberOfGuests;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
        this.packagePrice = packagePrice;
        this.extensionHours = extensionHours;
        this.totalAmount = totalAmount;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getCustomerName() { return customerName; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }
    public String getEventType() { return eventType; }
    public String getEventDate() { return eventDate; }
    public String getEventTime() { return eventTime; }
    public String getPackageType() { return packageType; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public String getNotes() { return notes; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public int getPackagePrice() { return packagePrice; }
    public int getExtensionHours() { return extensionHours; }
    public int getTotalAmount() { return totalAmount; }
}