package model.entity;


//enumeration that defines all possible statuses of an event
//enum is a special Java datatype used to define a fixed set of constants
public enum EventStatus {

    //the event is still open and users can book available seats
    AVAILABLE,

    //all seats are booked and no more reservations can be made
    FULLY_BOOKED,

    //the event has already taken place and is no longer active
    FINISHED,

    //the event has been cancelled and will not take place
    CANCELLED
}

