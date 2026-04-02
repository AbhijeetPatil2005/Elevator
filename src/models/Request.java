package models;

public class Request {
    private int sourceFloor;
    private int destinationFloor;
    private long timestamp;

    public Request(int sourceFloor, int destinationFloor) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = destinationFloor;
        this.timestamp = System.currentTimeMillis();
    }

    public int getSourceFloor() {
        return sourceFloor;
    }

    public int getDestinationFloor() {
        return destinationFloor;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Request{" +
                "sourceFloor=" + sourceFloor +
                ", destinationFloor=" + destinationFloor +
                ", timestamp=" + timestamp +
                '}';
    }
}