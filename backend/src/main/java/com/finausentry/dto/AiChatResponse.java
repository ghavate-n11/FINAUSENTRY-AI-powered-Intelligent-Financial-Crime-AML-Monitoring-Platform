package com.finausentry.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AiChatResponse {

    private String reply;
    private String category;
    private List<String> keyIndicators;
    private String disclaimer;
    private LocalDateTime timestamp;

    public AiChatResponse() {
        this.timestamp = LocalDateTime.now();
        this.disclaimer = "Decision-support notice: AI-generated AML insights assist human analysts and do not independently determine criminality.";
    }

    public AiChatResponse(String reply, String category, List<String> keyIndicators) {
        this();
        this.reply = reply;
        this.category = category;
        this.keyIndicators = keyIndicators;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getKeyIndicators() {
        return keyIndicators;
    }

    public void setKeyIndicators(List<String> keyIndicators) {
        this.keyIndicators = keyIndicators;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
