package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 样衣借样操作记录仓储
 */
@Repository
public interface SampleGarmentBorrowRecordRepository extends DomainRepository<SampleGarmentBorrowRecord, Long> {

    /**
     * 根据借样单ID查询操作记录（按时间倒序）
     */
    List<SampleGarmentBorrowRecord> findByBorrowIdOrderByOperationTimeDesc(Long borrowId);

    /**
     * 查询借样操作记录（支持条件查询）
     */
    @Query("SELECT r FROM SampleGarmentBorrowRecord r " +
        "JOIN SampleGarmentBorrowOrder b ON r.borrowId = b.id " +
        "JOIN SampleGarmentBorrowLine l ON r.borrowLineId = l.id " +
        "JOIN Stock s ON l.stock.id = s.id " +
        "WHERE (:borrowId IS NULL OR r.borrowId = :borrowId) " +
        "AND (:borrowNoKeyword IS NULL OR b.no LIKE '%' || :borrowNoKeyword || '%') " +
        "AND (:styleNoKeyword IS NULL OR s.style.bulkStyleNo LIKE '%' || :styleNoKeyword || '%') " +
        "AND (:borrowerKeyword IS NULL OR b.borrower LIKE '%' || :borrowerKeyword || '%') " +
        "AND (:operationTimeFrom IS NULL OR r.operationTime >= :operationTimeFrom) " +
        "AND (:operationTimeTo IS NULL OR r.operationTime <= :operationTimeTo) " +
        "AND (:operationType IS NULL OR r.operationType = :operationType) " +
        "ORDER BY r.operationTime DESC")
    Page<SampleGarmentBorrowRecord> queryRecords(
        @Param("borrowId") Long borrowId,
        @Param("borrowNoKeyword") String borrowNoKeyword,
        @Param("styleNoKeyword") String styleNoKeyword,
        @Param("borrowerKeyword") String borrowerKeyword,
        @Param("operationTimeFrom") LocalDateTime operationTimeFrom,
        @Param("operationTimeTo") LocalDateTime operationTimeTo,
        @Param("operationType") SampleGarmentBorrowRecordType operationType,
        Pageable pageable);
}
