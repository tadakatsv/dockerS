package org.example.model;

import java.time.LocalDate;

public class ConnectionRequest {
    private int id;
    private int clientId;
    private int areaId;
    private int contractId;
    private LocalDate requestDate;
    private String status;

    public ConnectionRequest() {}

    public ConnectionRequest(int clientId, int areaId, int contractId, LocalDate requestDate, String status) {
        this.clientId = clientId;
        this.areaId = areaId;
        this.contractId = contractId;
        this.requestDate = requestDate;
        this.status = status;
    }

    public ConnectionRequest(int id, int clientId, int areaId, int contractId, LocalDate requestDate, String status) {
        this.id = id;
        this.clientId = clientId;
        this.areaId = areaId;
        this.contractId = contractId;
        this.requestDate = requestDate;
        this.status = status;
    }

    // Getters & setters

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getAreaId() { return areaId; }
    public int getContractId() { return contractId; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    public void setContractId(int contractId) { this.contractId = contractId; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "ConnectionRequest{" +
                "id=" + id +
                ", clientId=" + clientId +
                ", areaId=" + areaId +
                ", contractId=" + contractId +
                ", requestDate=" + requestDate +
                ", status='" + status + '\'' +
                '}';
    }
}
