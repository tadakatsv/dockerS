package org.example.model;

public class ConnectedArea {
    private int id;
    private String name;
    private boolean isConnected;

    public ConnectedArea(String name, boolean isConnected) {
        this.name = name;
        this.isConnected = isConnected;
    }

    public ConnectedArea(String name) {
        this.name = name;
        this.isConnected = false;
    }

    public ConnectedArea(int id, String name, boolean isConnected) {
        this.id = id;
        this.name = name;
        this.isConnected = isConnected;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean isConnected() { return isConnected; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setConnected(boolean connected) { isConnected = connected; }

    @Override
    public String toString() {
        return id + ": " + name + (isConnected ? " ✅" : " ❌");
    }
}
