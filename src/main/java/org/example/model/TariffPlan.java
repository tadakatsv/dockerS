package org.example.model;

public class TariffPlan {
    private int id;
    private String name;
    private double monthlyFee;
    private String speed;
    private String description;

    public TariffPlan() {}

    public TariffPlan(String name, double monthlyFee, String speed, String description) {
        this.name = name;
        this.monthlyFee = monthlyFee;
        this.speed = speed;
        this.description = description;
    }

    public TariffPlan(int id, String name, double monthlyFee, String speed, String description) {
        this.id = id;
        this.name = name;
        this.monthlyFee = monthlyFee;
        this.speed = speed;
        this.description = description;
    }

    // Геттери і сеттери

    public int getId() { return id; }
    public String getName() { return name; }
    public double getMonthlyFee() { return monthlyFee; }
    public String getSpeed() { return speed; }
    public String getDescription() { return description; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMonthlyFee(double monthlyFee) { this.monthlyFee = monthlyFee; }
    public void setSpeed(String speed) { this.speed = speed; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return String.format("%s — %.0f₴ / %S Mbps", name, monthlyFee, speed);
    }

}
