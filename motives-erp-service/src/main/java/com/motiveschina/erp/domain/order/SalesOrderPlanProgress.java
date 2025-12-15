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
public class SalesOrderPlanProgress {

    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private SalesOrderPlanBudgetStatus budgetStatus = SalesOrderPlanBudgetStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_plan_status", nullable = false, length = 20)
    private SalesOrderPlanMaterialStatus materialPlanStatus = SalesOrderPlanMaterialStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "production_plan_status", nullable = false, length = 20)
    private SalesOrderPlanProductionStatus productionPlanStatus = SalesOrderPlanProductionStatus.PENDING;

    @Column(name = "material_plan_generated_at")
    private LocalDateTime materialPlanGeneratedAt;

    @Column(name = "production_plan_generated_at")
    private LocalDateTime productionPlanGeneratedAt;

    public static SalesOrderPlanProgress empty() {
        return new SalesOrderPlanProgress();
    }

    public void submitMaterialPlan() {
        this.materialPlanStatus = SalesOrderPlanMaterialStatus.COMPLETED;
        this.materialPlanGeneratedAt = LocalDateTime.now();
    }

    public void pendingMaterialPlan() {
        this.materialPlanStatus = SalesOrderPlanMaterialStatus.PENDING;
    }

    public void submitProductionPlan() {
        this.productionPlanStatus = SalesOrderPlanProductionStatus.COMPLETED;
        this.productionPlanGeneratedAt = LocalDateTime.now();
    }

    public void pendingProductionPlan() {
        this.productionPlanStatus = SalesOrderPlanProductionStatus.PENDING;
    }

    public void updateBudgetStatus(boolean allCompleted, boolean hasDraft) {
        if (allCompleted) {
            this.budgetStatus = SalesOrderPlanBudgetStatus.COMPLETED;
        } else if (hasDraft) {
            this.budgetStatus = SalesOrderPlanBudgetStatus.IN_PROGRESS;
        } else {
            this.budgetStatus = SalesOrderPlanBudgetStatus.PENDING;
        }
    }
}
