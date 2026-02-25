package com.admission.crm.entity;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;
import com.admission.crm.entity.Department;
@Entity
@Table(name = "programs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private String courseType; // UG, PG

    @Column(nullable = false)
    private String entryType; // Regular, Lateral

    @Column(nullable = false)
    private Integer totalIntake;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @ToString.Exclude
    private Department department;

    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    @ToString.Exclude
    private List<SeatQuota> quotas = new ArrayList<>();


    // Validate quota sum equals intake
    public boolean validateQuotaSum() {

        if (quotas == null || totalIntake == null) {
            return false;
        }

        int sum = quotas.stream()
                .mapToInt(q -> q.getTotalSeats() != null ? q.getTotalSeats() : 0)
                .sum();

        return sum == totalIntake;
    }

    public int getIntake() {
        return 0;
    }
}