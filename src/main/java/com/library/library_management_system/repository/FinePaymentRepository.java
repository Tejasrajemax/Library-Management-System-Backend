
package com.library.library_management_system.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.library.library_management_system.model.FinePayment;

import jakarta.persistence.LockModeType;

public interface FinePaymentRepository extends JpaRepository<FinePayment, Long> {

    // Find payment using Cashfree order ID
    Optional<FinePayment> findByOrderId(String orderId);

    // Check whether an order already exists
    boolean existsByOrderId(String orderId);

    // Database locking : prevent
// @Lock : tells Spring Data JPA that this database query should use a lock.
    // PESSIMISTIC_WRITE asks the database to lock the selected payment record while a transaction is processing it.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    
// @Query : tells Spring Data JPA what database query to execute.
    @Query("SELECT p FROM FinePayment p WHERE p.orderId = :orderId")
                            // @Param : This connects the Java method parameter to :orderId in the query.
    Optional<FinePayment> findByOrderIdForUpdate(@Param ("orderId") String orderId);

// Add total fine collection
// SUM(p.amount) adds all payment amounts.
// WHERE fp.status = :status selects only payments with the requested status.
    @Query("SELECT SUM(fp.amount) FROM FinePayment fp WHERE fp.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") FinePayment.PaymentStatus status);
}
