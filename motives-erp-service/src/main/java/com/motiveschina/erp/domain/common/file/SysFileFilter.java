package com.motiveschina.erp.domain.common.file;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class SysFileFilter implements DomainFilter<SysFile> {

    private String directory;
    private String name;
    private String extension;
    private String bizType;
    private Long bizId;
    private String hash;

    @Override
    public Specification<SysFile> toSpec() {
        return Specifications.query(SysFile.class)
            .and(StringUtils.isNotBlank(this.directory), (root, query, builder) -> builder.equal(root.get("directory"), this.directory))
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.extension), (root, query, builder) -> builder.equal(root.get("extension"), this.extension))
            .and(StringUtils.isNotBlank(this.bizType), (root, query, builder) -> builder.equal(root.get("bizType"), this.bizType))
            .and(Objects.nonNull(this.bizId), (root, query, builder) -> builder.equal(root.get("bizId"), this.bizId))
            .and(StringUtils.isNotBlank(this.hash), (root, query, builder) -> builder.equal(root.get("hash"), this.hash))
            .getSpec();
    }
}
