package com.railway;

import java.sql.Timestamp;

public class Booking {
    private int bookingId;
    private int userId;
    private int trainId;
    private int seatsBooked;
    private Timestamp bookingDate;

    public Booking() {}

    public Booking(int bookingId, int userId, int trainId, int seatsBooked, Timestamp bookingDate) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.trainId = trainId;
        this.seatsBooked = seatsBooked;
        this.bookingDate = bookingDate;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }

    public int getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(int seatsBooked) { this.seatsBooked = seatsBooked; }

    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }

    @Override
    public String toString() {
        return String.format("Booking id=%d, userId=%d, trainId=%d, seats=%d, date=%s ",
                bookingId, userId, trainId, seatsBooked, bookingDate);
    }
}
