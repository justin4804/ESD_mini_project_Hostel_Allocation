package com.esd.hostel.repository;

import com.esd.hostel.entity.HostelRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HostelRoomRepository extends JpaRepository<HostelRoom, Long> {

    /**
     * Filtered + paginated room search.
     *  availability   : 'ALL' | 'AVAILABLE' | 'ALLOCATED'
     *  floor          : null = any floor
     *  hostelPattern  : lower-case LIKE pattern, '%' when no filter
     *  hasSearch      : false = ignore searchPattern
     *  searchPattern  : lower-case LIKE pattern matched on room number, roll number or occupant name
     */
    @Query(value = """
            SELECT r FROM HostelRoom r LEFT JOIN FETCH r.student s
            WHERE (:availability = 'ALL'
                   OR (:availability = 'AVAILABLE' AND s IS NULL)
                   OR (:availability = 'ALLOCATED' AND s IS NOT NULL))
              AND (:floor IS NULL OR r.floor = :floor)
              AND LOWER(r.name) LIKE :hostelPattern
              AND (:hasSearch = false
                   OR LOWER(r.roomNumber) LIKE :searchPattern
                   OR LOWER(s.rollNumber) LIKE :searchPattern
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :searchPattern)
            """,
            countQuery = """
            SELECT COUNT(r) FROM HostelRoom r LEFT JOIN r.student s
            WHERE (:availability = 'ALL'
                   OR (:availability = 'AVAILABLE' AND s IS NULL)
                   OR (:availability = 'ALLOCATED' AND s IS NOT NULL))
              AND (:floor IS NULL OR r.floor = :floor)
              AND LOWER(r.name) LIKE :hostelPattern
              AND (:hasSearch = false
                   OR LOWER(r.roomNumber) LIKE :searchPattern
                   OR LOWER(s.rollNumber) LIKE :searchPattern
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :searchPattern)
            """)
    Page<HostelRoom> search(@Param("availability") String availability,
                            @Param("floor") Integer floor,
                            @Param("hostelPattern") String hostelPattern,
                            @Param("hasSearch") boolean hasSearch,
                            @Param("searchPattern") String searchPattern,
                            Pageable pageable);

    @Query("SELECT r FROM HostelRoom r LEFT JOIN FETCH r.student WHERE r.id = :id")
    Optional<HostelRoom> findWithStudentById(@Param("id") Long id);

    /** The room currently held by a student (used to enforce "one room per student"). */
    @Query("SELECT r FROM HostelRoom r JOIN FETCH r.student s WHERE s.id = :studentId")
    Optional<HostelRoom> findWithStudentByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT DISTINCT r.name FROM HostelRoom r ORDER BY r.name")
    List<String> findHostelNames();

    @Query("SELECT DISTINCT r.floor FROM HostelRoom r ORDER BY r.floor")
    List<Integer> findFloors();
}
