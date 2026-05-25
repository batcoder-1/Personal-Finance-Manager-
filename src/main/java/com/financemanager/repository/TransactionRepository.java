package com.financemanager.repository;

import com.financemanager.entity.Transaction;
import com.financemanager.entity.TransactionType;
import com.financemanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Transaction entity
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findByUserOrderByDateDesc(User user, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
           "AND t.date BETWEEN :startDate AND :endDate " +
           "ORDER BY t.date DESC")
    Page<Transaction> findByUserAndDateRange(
            @Param("user") User user,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
           "AND t.category.id = :categoryId " +
           "ORDER BY t.date DESC")
    Page<Transaction> findByUserAndCategory(
            @Param("user") User user,
            @Param("categoryId") Long categoryId,
            Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
           "AND t.type = :type " +
           "AND t.date BETWEEN :startDate AND :endDate")
    List<Transaction> findByUserAndTypeAndDateRange(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = :type " +
           "AND t.date BETWEEN :startDate AND :endDate")
    BigDecimal sumByUserAndTypeAndDateRange(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
