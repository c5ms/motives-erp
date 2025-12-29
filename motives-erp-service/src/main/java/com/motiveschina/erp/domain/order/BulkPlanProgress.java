package com.motiveschina.erp.domain.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Embeddable
@Getter
@Setter(AccessLevel.PROTECTED)
@EqualsAndHashCode
public class BulkPlanProgress {

    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private BulkPlanBudgetStatus budgetStatus = BulkPlanBudgetStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_plan_status", nullable = false, length = 20)
    private BulkPlanMaterialStatus materialPlanStatus = BulkPlanMaterialStatus.PENDING;

    @Column(name = "material_plan_generated_at")
    private LocalDateTime materialPlanGeneratedAt;

    public static BulkPlanProgress empty() {
        return new BulkPlanProgress();
    }

    public void submitMaterialPlan() {
        this.materialPlanStatus = BulkPlanMaterialStatus.COMPLETED;
        this.materialPlanGeneratedAt = LocalDateTime.now();
    }

    public void pendingMaterialPlan() {
        this.materialPlanStatus = BulkPlanMaterialStatus.PENDING;
    }

    public void updateBudgetStatus(boolean allCompleted, boolean hasDraft) {
        if (allCompleted) {
            this.budgetStatus = BulkPlanBudgetStatus.COMPLETED;
        } else if (hasDraft) {
            this.budgetStatus = BulkPlanBudgetStatus.IN_PROGRESS;
        } else {
            this.budgetStatus = BulkPlanBudgetStatus.PENDING;
        }
    }
}
