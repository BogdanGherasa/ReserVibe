package org.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Slot extends PanacheEntity {
    public String time;
    public boolean available;

    public Slot() {}

    public Slot(String time, boolean available) {
        this.time = time;
        this.available = available;
    }
}
