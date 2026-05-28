package com.hermosas.app.models;

public class AvailableSlot {
    private int id;
    private String slotDate;
    private int isAvailable;
    private String notes;

    public AvailableSlot(int id, String slotDate, int isAvailable, String notes) {
        this.id = id;
        this.slotDate = slotDate;
        this.isAvailable = isAvailable;
        this.notes = notes;
    }

    public int getId() { return id; }
    public String getSlotDate() { return slotDate; }
    public int getIsAvailable() { return isAvailable; }
    public String getNotes() { return notes; }
}