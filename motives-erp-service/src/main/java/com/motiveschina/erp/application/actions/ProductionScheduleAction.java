package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 生产排产权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProductionScheduleAction implements Action {

    /**
     * 排产（首次确认排产）
     */
    private Allow schedule = Allow.deny();

    /**
     * 创建核料单
     */
    private Allow createMaterialReturn = Allow.deny();

    /**
     * 取消排产
     */
    private Allow cancelSchedule = Allow.deny();

    /**
     * 追踪排产进度
     */
    private Allow track = Allow.deny();

}
