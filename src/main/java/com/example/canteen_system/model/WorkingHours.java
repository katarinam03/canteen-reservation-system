package com.example.canteen_system.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Embeddable;

@Embeddable
public class WorkingHours {
    private String meal;
    @JsonProperty("from")
    private String fromTime;
    @JsonProperty("to")
    private String toTime;

    public WorkingHours(){}

    public WorkingHours(String meal, String from, String to) {
        this.meal = meal;
        this.fromTime = from;
        this.toTime = to;
    }

    public String getMeal() {
        return meal;
    }

    public void setMeal(String meal) {
        this.meal = meal;
    }

    public String getFromTime() {
        return fromTime;
    }

    public void setFromTime(String fromTime) {
        this.fromTime = fromTime;
    }

    public String getToTime() {
        return toTime;
    }

    public void setToTime(String toTime) {
        this.toTime = toTime;
    }
}
