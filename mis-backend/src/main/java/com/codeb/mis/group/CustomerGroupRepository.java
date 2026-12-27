package com.codeb.mis.group;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerGroupRepository extends JpaRepository<CustomerGroup, Integer> {
    Optional<CustomerGroup> findByGroupNameIgnoreCase(String groupName);
    List<CustomerGroup> findAllByOrderByActiveDescGroupNameAsc();
}
