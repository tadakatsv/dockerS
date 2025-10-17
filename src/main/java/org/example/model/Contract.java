package org.example.model;

import java.time.LocalDate;

public class Contract {
    private int id;
    private int clientId;
    private int tariffId;
    private LocalDate validUntil;
    private boolean isActive;

    public Contract() {}

    public Contract(int clientId, int tariffId, LocalDate validUntil, boolean isActive) {
        this.clientId = clientId;
        this.tariffId = tariffId;
        this.validUntil = validUntil;
        this.isActive = isActive;
    }

    public Contract(int id, int clientId, int tariffId, LocalDate validUntil, boolean isActive) {
        this.id = id;
        this.clientId = clientId;
        this.tariffId = tariffId;
        this.validUntil = validUntil;
        this.isActive = isActive;
    }

    // Геттери та сеттери...
    public int getId() {
        return id;
    }

    public int getClientId() {
        return clientId;
    }

    public int getTariffId() {
        return tariffId;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public void setTariffId(int tariffId) {
        this.tariffId = tariffId;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return "Contract{" +
                "id=" + id +
                ", clientId=" + clientId +
                ", tariffId=" + tariffId +
                ", validUntil=" + validUntil +
                ", isActive=" + isActive +
                '}';
    }
}
