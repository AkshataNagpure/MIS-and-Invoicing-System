package com.codeb.mis.chain;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerChainRepository extends JpaRepository<CustomerChain, Integer> {

    boolean existsByGroup_GroupId(Integer groupId);

    long countByGroup_GroupId(Integer groupId);

    Optional<CustomerChain> findByGstnNoIgnoreCase(String gstnNo);

    @EntityGraph(attributePaths = "group")
    List<CustomerChain> findAllByOrderByActiveDescCompanyNameAsc();

    @EntityGraph(attributePaths = "group")
    List<CustomerChain> findByGroup_GroupIdOrderByActiveDescCompanyNameAsc(Integer groupId);

    @EntityGraph(attributePaths = "group")
    Optional<CustomerChain> findWithGroupByChainId(Integer chainId);
}
