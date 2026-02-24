package com.motiveschina.erp.domain.sys.comment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends DomainRepository<Comment, Long> {
}
