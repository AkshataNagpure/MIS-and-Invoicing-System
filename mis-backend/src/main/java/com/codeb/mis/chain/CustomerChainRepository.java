package com.codeb.mis.chain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerChainRepository extends JpaRepository<CustomerChain, Integer> {
    boolean existsByGroup_GroupId(Integer groupId);
    long countByGroup_GroupId(Integer groupId);
}
