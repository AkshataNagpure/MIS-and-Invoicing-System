package com.codeb.mis.zone;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ZoneRepository extends JpaRepository<Zone, Integer> {

    boolean existsByBrand_BrandId(Integer brandId);

    long countByBrand_BrandId(Integer brandId);

    Optional<Zone> findByZoneNameIgnoreCaseAndBrand_BrandId(String zoneName, Integer brandId);

    @EntityGraph(attributePaths = { "brand", "brand.chain", "brand.chain.group" })
    @Query("""
            SELECT z FROM Zone z
            WHERE (:groupId IS NULL OR z.brand.chain.group.groupId = :groupId)
              AND (:chainId IS NULL OR z.brand.chain.chainId = :chainId)
              AND (:brandId IS NULL OR z.brand.brandId = :brandId)
            ORDER BY z.active DESC, z.zoneName ASC
            """)
    List<Zone> findFiltered(
            @Param("groupId") Integer groupId,
            @Param("chainId") Integer chainId,
            @Param("brandId") Integer brandId);

    @EntityGraph(attributePaths = { "brand", "brand.chain", "brand.chain.group" })
    Optional<Zone> findWithHierarchyByZoneId(Integer zoneId);
}
