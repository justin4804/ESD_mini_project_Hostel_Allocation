package com.esd.hostel.repository;

import com.esd.hostel.entity.Student;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailIgnoreCase(String email);

    /** Students who currently hold no room, optionally filtered by roll number / name. */
    @Query("""
            SELECT s FROM Student s
            WHERE NOT EXISTS (SELECT 1 FROM HostelRoom r WHERE r.student = s)
              AND (:hasSearch = false
                   OR LOWER(s.rollNumber) LIKE :pattern
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :pattern)
            ORDER BY s.rollNumber
            """)
    List<Student> findUnallocated(@Param("hasSearch") boolean hasSearch,
                                  @Param("pattern") String pattern,
                                  Pageable pageable);
}
