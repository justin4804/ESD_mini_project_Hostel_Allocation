package com.esd.hostel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One row of the "Hostel" table = one room. student == null means the room is available. */
@Entity
@Table(name = "Hostel")
@Getter @Setter @NoArgsConstructor
public class HostelRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;                       // hostel name, e.g. "Kaveri Hostel"

    @Column(nullable = false)
    private Integer floor;

    @Column(name = "room_number", nullable = false, length = 10)
    private String roomNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", unique = true)
    private Student student;

    /** Optimistic locking: two admins editing the same room => second save fails with a 409. */
    @Version
    private Long version;

    public boolean isAvailable() {
        return student == null;
    }

    public void assignTo(Student s) {
        this.student = s;
    }

    public void clear() {
        this.student = null;
    }
}
