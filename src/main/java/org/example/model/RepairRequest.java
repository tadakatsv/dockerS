package org.example.model;

import java.time.LocalDate;

public class RepairRequest {
    private int id;
    private int clientId;
    private int areaId;
    private int contractId; // нове поле
    private LocalDate submittedDate;
    private String priority;
    private String status;

    public RepairRequest() {}

    public RepairRequest(int clientId, int areaId, int contractId, LocalDate submittedDate, String priority, String status) {
        this.clientId = clientId;
        this.areaId = areaId;
        this.contractId = contractId;
        this.submittedDate = submittedDate;
        this.priority = priority;
        this.status = status;
    }

    public RepairRequest(int id, int clientId, int areaId, int contractId, LocalDate submittedDate, String priority, String status) {
        this.id = id;
        this.clientId = clientId;
        this.areaId = areaId;
        this.contractId = contractId;
        this.submittedDate = submittedDate;
        this.priority = priority;
        this.status = status;
    }

    // Getters and setters...

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getAreaId() { return areaId; }
    public int getContractId() { return contractId; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    public void setContractId(int contractId) { this.contractId = contractId; }
    public void setSubmittedDate(LocalDate submittedDate) { this.submittedDate = submittedDate; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "RepairRequest{" +
                "id=" + id +
                ", clientId=" + clientId +
                ", areaId=" + areaId +
                ", contractId=" + contractId +
                ", submittedDate=" + submittedDate +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
