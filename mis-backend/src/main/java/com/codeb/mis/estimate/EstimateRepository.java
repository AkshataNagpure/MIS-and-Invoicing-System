package com.codeb.mis.estimate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface EstimateRepository extends JpaRepository<Estimate, Integer> {

    long countByActiveTrue();

    long countByActiveFalse();

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    @Query("""
            SELECT e FROM Estimate e
            WHERE (:groupId IS NULL OR e.chain.group.groupId = :groupId)
              AND (:brandName IS NULL OR LOWER(e.brandName) = LOWER(:brandName))
              AND (:active IS NULL OR e.active = :active)
            ORDER BY e.active DESC, e.estimatedId DESC
            """)
    List<Estimate> findFiltered(
            @Param("groupId") Integer groupId,
            @Param("brandName") String brandName,
            @Param("active") Boolean active);

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    Optional<Estimate> findWithChainAndGroupByEstimatedId(Integer estimatedId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Estimate e WHERE e.estimatedId = :estimatedId")
    Optional<Estimate> findLockedByEstimatedId(@Param("estimatedId") Integer estimatedId);

    @Query("""
            SELECT e FROM Estimate e
            WHERE e.chain.chainId = :chainId
              AND LOWER(e.brandName) = LOWER(:brandName)
              AND LOWER(e.zoneName) = LOWER(:zoneName)
              AND LOWER(e.service) = LOWER(:service)
              AND e.deliveryDate = :deliveryDate
            """)
    Optional<Estimate> findDuplicate(
            @Param("chainId") Integer chainId,
            @Param("brandName") String brandName,
            @Param("zoneName") String zoneName,
            @Param("service") String service,
            @Param("deliveryDate") LocalDate deliveryDate);
}
