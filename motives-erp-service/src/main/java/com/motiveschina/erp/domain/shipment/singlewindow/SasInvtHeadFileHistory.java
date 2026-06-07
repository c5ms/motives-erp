package com.motiveschina.erp.domain.shipment.singlewindow;

import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 加贸手册上传文件历史（每次导入 Excel 生成一条记录，对应一个 SysFile）
 */
@Table(name = "sas_invt_head_file_history")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SasInvtHeadFileHistory extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "sas_npts_eml_head_id")
    private SasNptsEmlHead sasNptsEmlHead;

    /**
     * 本次导入对应的文件（业务上 1:1，关系由本实体维护）
     */
    @ManyToOne
    @JoinColumn(name = "sys_file_id")
    private SysFile sysFile;

}
