package com.codeb.mis.invoice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    @Query("SELECT COALESCE(MAX(i.invoiceNo), 1000) FROM Invoice i")
    Integer findMaxInvoiceNo();

    boolean existsByInvoiceNo(Integer invoiceNo);

    boolean existsByEstimate_EstimatedIdAndDateOfPayment(Integer estimatedId, LocalDateTime dateOfPayment);

    @EntityGraph(attributePaths = { "estimate", "chain", "chain.group" })
    List<Invoice> findAllByOrderByInvoiceNoDesc();

    @EntityGraph(attributePaths = { "estimate", "chain", "chain.group" })
    Optional<Invoice> findWithDetailsById(Integer id);

    @EntityGraph(attributePaths = { "estimate", "chain", "chain.group" })
    List<Invoice> findByEstimate_EstimatedIdOrderByInvoiceNoDesc(Integer estimatedId);

    @EntityGraph(attributePaths = { "estimate", "chain", "chain.group" })
    @Query("""
            SELECT i FROM Invoice i
            WHERE (:query IS NULL OR :query = ''
                OR STR(i.invoiceNo) LIKE CONCAT('%', :query, '%')
                OR STR(i.estimate.estimatedId) LIKE CONCAT('%', :query, '%')
                OR STR(i.chain.chainId) LIKE CONCAT('%', :query, '%')
                OR LOWER(i.chain.companyName) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY i.invoiceNo DESC
            """)
    List<Invoice> search(@Param("query") String query);
}
