package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seat_quotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SeatQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    @ToString.Exclude
    private Program program;

    @Column(nullable = false, length = 50)
    private String quotaType; // KCET, COMEDK, MANAGEMENT

    @Column(nullable = false)
    private Integer totalSeats;

    @Column(nullable = false)
    @Builder.Default
    private Integer allocatedSeats = 0;

    // Check if quota is full
    public boolean isFull() {

        if (totalSeats == null || allocatedSeats == null) {
            return true;
        }

        return allocatedSeats >= totalSeats;
    }

    // Remaining seats
    public int getRemainingSeats() {

        if (totalSeats == null || allocatedSeats == null) {
            return 0;
        }

        return Math.max(0, totalSeats - allocatedSeats);
    }

    // Percentage filled
    public double getFillPercentage() {

        if (totalSeats == null || totalSeats == 0) {
            return 0.0;
        }

        return (allocatedSeats != null ? allocatedSeats : 0) * 100.0 / totalSeats;
    }

    // Increment seats
    public void incrementAllocatedSeats() {

        if (isFull()) {
            throw new IllegalStateException("Quota " + quotaType + " is full");
        }

        if (allocatedSeats == null) {
            allocatedSeats = 0;
        }

        allocatedSeats++;
    }

    // Decrement seats
    public void decrementAllocatedSeats() {

        if (allocatedSeats == null || allocatedSeats <= 0) {
            return;
        }

        allocatedSeats--;
    }
}