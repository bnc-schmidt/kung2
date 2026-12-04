package beng.kung.client;

public class MessageRequest {
    private long timeRequested;
    private String messageRequested;

    public MessageRequest(String commandRequested, long timeRequested) {
        this.messageRequested = commandRequested;
        this.timeRequested = timeRequested;
    }

    public String getMessageRequested() {
        return messageRequested;
    }

    public long getTimeRequested() {
        return timeRequested;
    }
}
