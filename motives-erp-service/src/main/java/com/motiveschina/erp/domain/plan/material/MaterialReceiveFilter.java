package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialReceiveFilter implements DomainFilter<MaterialReceive> {

    private Long scheduleId;
    private Long factoryId;
    private LocalDate receiveDateFrom;
    private LocalDate receiveDateTo;
    private String receiveNo;

    @Override
    public Specification<MaterialReceive> toSpec() {
        return Specifications.query(MaterialReceive.class)
            .and(Objects.nonNull(scheduleId), (root, query, builder) -> builder.equal(root.get(MaterialReceive.Fields.schedule).get("id"), scheduleId))
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(MaterialReceive.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(receiveDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialReceive.Fields.receiveDate), receiveDateFrom))
            .and(Objects.nonNull(receiveDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialReceive.Fields.receiveDate), receiveDateTo))
            .and(StringUtils.isNotBlank(receiveNo), (root, query, builder) -> builder.like(root.get(MaterialReceive.Fields.receiveNo), "%" + receiveNo + "%"))
            .getSpec();
    }
}
