package com.dgcm.billing.repository;

import com.dgcm.billing.domain.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    List<Invoice> findByTenantIdOrderByIssuedAtDesc(UUID tenantId);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
}