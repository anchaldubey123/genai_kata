package com.officesupply.dto;

public class RejectRequestDTO {

    private String rejectionReason;

    public RejectRequestDTO() {}

    public RejectRequestDTO(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
