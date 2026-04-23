package com.smartcampus.exception;

public class RoomNotEmptyException extends RuntimeException {
    private final String roomId;
    public RoomNotEmptyException(String roomId) {
        super("Room " + roomId + " still has active sensors");
        this.roomId = roomId;
    }
    public String getRoomId() { return roomId; }
}