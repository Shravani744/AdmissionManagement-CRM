
package com.admission.crm.entity;

import jakarta.persistence.*;

@Entity
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String programName;

    private int totalIntake;

    private int kcetSeats;

    private int comedkSeats;

    private int managementSeats;

    public Long getId() {
        return id;
    }

    public int getKcetSeats() {
        return kcetSeats;
    }

    public void setKcetSeats(int kcetSeats) {
        this.kcetSeats = kcetSeats;
    }

    public int getManagementSeats() {
        return managementSeats;
    }

    public void setManagementSeats(int managementSeats) {
        this.managementSeats = managementSeats;
    }
}