package com.codeb.mis.group;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerGroupRepository extends JpaRepository<CustomerGroup, Long> {
    Optional<CustomerGroup> findByNormalizedName(String normalizedName);
    List<CustomerGroup> findAllByOrderByActiveDescGroupNameAsc();
}
