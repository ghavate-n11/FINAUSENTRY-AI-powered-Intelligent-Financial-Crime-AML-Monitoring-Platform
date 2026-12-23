package com.finausentry.dto;

import com.finausentry.model.AlertStatus;
import jakarta.validation.constraints.NotNull;

public class AlertUpdateRequest {

    @NotNull(message = "Alert status is required")
    private AlertStatus status;

    private String assignedTo;
    private String resolutionNotes;

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}
