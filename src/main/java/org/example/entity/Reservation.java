package org.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Reservation extends PanacheEntity {
    public Long slotId;
    public String clientToken;

    public Reservation() {}

    public Reservation(Long slotId, String clientToken) {
        this.slotId = slotId;
        this.clientToken = clientToken;
    }
}
