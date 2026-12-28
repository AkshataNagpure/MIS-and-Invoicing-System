package com.codeb.mis.brand;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Integer> {

    boolean existsByChain_ChainId(Integer chainId);

    long countByChain_ChainId(Integer chainId);

    Optional<Brand> findByBrandNameIgnoreCaseAndChain_ChainId(String brandName, Integer chainId);

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    List<Brand> findAllByOrderByActiveDescBrandNameAsc();

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    List<Brand> findByChain_ChainIdOrderByActiveDescBrandNameAsc(Integer chainId);

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    List<Brand> findByChain_Group_GroupIdOrderByActiveDescBrandNameAsc(Integer groupId);

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    List<Brand> findByChain_ChainIdAndChain_Group_GroupIdOrderByActiveDescBrandNameAsc(
            Integer chainId,
            Integer groupId);

    @EntityGraph(attributePaths = { "chain", "chain.group" })
    Optional<Brand> findWithChainAndGroupByBrandId(Integer brandId);
}
