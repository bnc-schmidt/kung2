package beng.kung.client;

import beng.kung.client.config.Channel;

public class MessageRequest {
    private String messageRequested;
    private long timeRequested;
    private Channel channelRequested;

    public MessageRequest(String messageRequested, long timeRequested, Channel channelRequested) {
        this.messageRequested = messageRequested;
        this.timeRequested = timeRequested;
        this.channelRequested = channelRequested;
    }

    public String getMessageRequested() {
        return messageRequested;
    }

    public long getTimeRequested() {
        return timeRequested;
    }

    public Channel getChannelRequested() {
        return channelRequested;
    }
}
