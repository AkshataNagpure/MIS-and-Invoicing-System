package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoicePaymentRepository extends JpaRepository<InvoicePayment, Integer> {

    List<InvoicePayment> findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(Integer estimatedId);

    Optional<InvoicePayment> findByPaymentIdAndEstimate_EstimatedId(Integer paymentId, Integer estimatedId);

    boolean existsByInvoice_Id(Integer invoiceId);

    @Query("SELECT COALESCE(SUM(p.amountPaid), 0) FROM InvoicePayment p WHERE p.estimate.estimatedId = :estimatedId")
    BigDecimal sumAmountPaidByEstimatedId(@Param("estimatedId") Integer estimatedId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE InvoicePayment p SET p.invoice = NULL WHERE p.invoice.id = :invoiceId")
    int clearInvoiceReference(@Param("invoiceId") Integer invoiceId);
}
