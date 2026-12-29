package com.codeb.mis.invoice;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface InvoiceNumberSequenceRepository extends JpaRepository<InvoiceNumberSequence, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InvoiceNumberSequence s WHERE s.sequenceName = :name")
    Optional<InvoiceNumberSequence> findLockedBySequenceName(@Param("name") String name);
}
