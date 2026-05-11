package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SampleGarmentBorrowRecordRepository extends DomainRepository<SampleGarmentBorrowRecord, Long> {

    List<SampleGarmentBorrowRecord> findByBorrowIdOrderByOperationTimeDesc(Long borrowId);

    @Query("SELECT r FROM SampleGarmentBorrowRecord r " +
           "JOIN SampleGarmentBorrow b ON r.borrowId = b.id " +
           "JOIN SampleGarmentBorrowItem i ON r.borrowItemId = i.id " +
           "JOIN Stock s ON i.stock.id = s.id " +
           "WHERE (:borrowNoKeyword IS NULL OR b.no LIKE '%' || :borrowNoKeyword || '%') " +
           "AND (:styleNoKeyword IS NULL OR s.style.styleNo LIKE '%' || :styleNoKeyword || '%') " +
           "AND (:borrowerKeyword IS NULL OR b.borrower LIKE '%' || :borrowerKeyword || '%') " +
           "AND (:operationTimeFrom IS NULL OR r.operationTime >= :operationTimeFrom) " +
           "AND (:operationTimeTo IS NULL OR r.operationTime <= :operationTimeTo) " +
           "AND (:operationType IS NULL OR r.operationType = :operationType) " +
           "ORDER BY r.operationTime DESC")
    Page<SampleGarmentBorrowRecord> queryRecords(
        @Param("borrowNoKeyword") String borrowNoKeyword,
        @Param("styleNoKeyword") String styleNoKeyword,
        @Param("borrowerKeyword") String borrowerKeyword,
        @Param("operationTimeFrom") LocalDateTime operationTimeFrom,
        @Param("operationTimeTo") LocalDateTime operationTimeTo,
        @Param("operationType") SampleGarmentBorrowRecordType operationType,
        Pageable pageable);
}