package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.shared.model.BusinessMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 出运管理器
 * <p>
 * 负责：业务模式判定
 * </p>
 *
 * <h3>业务模式判定规则</h3>
 *
 * <h4>物料场景</h4>
 * <ul>
 *   <li>规则：不报关(tradeMode=NO_DECLARATION) → OTHER（无利润）</li>
 *   <li>规则：出口报关(tradeMode=EXPORT) + 国内seller + 国外buyer → DOMESTIC_PURCHASE_EXPORT（有利润）</li>
 *   <li>规则：出口报关 + 其他组合 → OTHER（无利润）</li>
 * </ul>
 *
 * <h4>成衣场景</h4>
 * <ul>
 *   <li>规则：不报关(tradeMode=NO_DECLARATION) → OTHER（无利润）</li>
 *   <li>规则：出口报关(tradeMode=EXPORT) + seller海外 → OVERSEAS_SHIPMENT</li>
 *   <li>规则：出口报关(tradeMode=EXPORT) + seller国内 → DOMESTIC_SHIPMENT</li>
 * </ul>
 *
 * <h3>触发时机</h3>
 * <p>
 * 出运委托保存时判定 → DeliveryRequestService.save()
 * </p>
 */
@Component
@RequiredArgsConstructor
public class ShipmentManager {

    /**
     * 判定业务模式
     * <p>
     * 场景：出运委托保存时，根据 tradeMode/seller/buyer 判定业务模式
     * </p>
     */
    public void determineBusinessMode(DeliveryRequest request) {
        var seller = request.getSeller();
        var tradeMode = request.getTradeMode();
        var buyer = request.getBuyer();

        // 规则：不报关 → OTHER
        if (tradeMode != DeliveryTradeMode.EXPORT) {
            request.setBusinessMode(BusinessMode.OTHER);
            return;
        }

        if (request.getGoodType() == DeliveryGoodType.MATERIAL) {

            // 规则：如果是物料出口，并且是国内主体出口给国外主体，则判定为国内物料出口业务模式
            if (seller.isDomestic() && buyer.isOverseas()) {
                request.setBusinessMode(BusinessMode.DOMESTIC_PURCHASE_EXPORT);
                return;
            }

        } else {
            // 规则：成衣场景 → OVERSEAS_SHIPMENT/DOMESTIC_SHIPMENT
            boolean sellerOverseas = Boolean.TRUE.equals(seller.getIsOverseas());
            request.setBusinessMode(sellerOverseas ? BusinessMode.OVERSEAS_SHIPMENT : BusinessMode.DOMESTIC_SHIPMENT);
            return;
        }

        request.setBusinessMode(BusinessMode.OTHER);
    }

}
