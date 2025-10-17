package org.example.model;
import java.time.LocalDate;

public class NewLineRequest {
    private int id;
    private int clientId;
    private int areaId;
    private LocalDate submittedDate;
    private String status;
    private String materialsNeeded;
    private String comment;

    public NewLineRequest(int clientId, int areaId, LocalDate submittedDate, String status, String materialsNeeded, String comment) {
        this.clientId = clientId;
        this.areaId = areaId;
        this.submittedDate = submittedDate;
        this.status = status;
        this.materialsNeeded = materialsNeeded;
        this.comment = comment;
    }

    public NewLineRequest(int id, int clientId, int areaId, LocalDate submittedDate,
                          String materialsNeeded, String comment, String status) {
        this.id = id;
        this.clientId = clientId;
        this.areaId = areaId;
        this.submittedDate = submittedDate;
        this.materialsNeeded = materialsNeeded;
        this.comment = comment;
        this.status = status;
    }


    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getAreaId() { return areaId; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public String getStatus() { return status; }
    public String getMaterialsNeeded() { return materialsNeeded; }
    public String getComment() { return comment; }

    public void setId(int id) { this.id = id; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    public void setSubmittedDate(LocalDate submittedDate) { this.submittedDate = submittedDate; }
    public void setStatus(String status) { this.status = status; }
    public void setMaterialsNeeded(String materialsNeeded) { this.materialsNeeded = materialsNeeded; }
    public void setComment(String comment) { this.comment = comment; }

    @Override
    public String toString() {
        return id + ". Клієнт: " + clientId + ", Зона: " + areaId + ", Дата: " + submittedDate + ", Статус: " + status;
    }
}
