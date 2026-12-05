package com.esd.hostel.repository;

import com.esd.hostel.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** Fetches the department in the same query so no lazy loading is needed outside a transaction. */
    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE LOWER(e.email) = LOWER(:email)")
    Optional<Employee> findByEmailWithDepartment(@Param("email") String email);
}
