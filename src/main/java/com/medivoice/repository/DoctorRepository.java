package com.medivoice.repository;

import com.medivoice.model.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor,Long> {
   @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id= :doctorId")
    Optional<Doctor>findByIdForUpdate(
            @Param("doctorId")Long doctorId
   );

   List<Doctor>findByNameContainingIgnoreCase(
           String name );

   List<Doctor> findBySpecialtyContainingIgnoreCase(
           String specialty);
}
