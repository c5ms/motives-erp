import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SampleBomSkuConfigDto } from '@/application/model/dto/SampleBomSkuConfigDto.ts';

export interface SampleBomDto {
  id?: number;
  sampleOrderId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  category?: string;
  purchaseConsumption?: number;
  acquireType?: string;
  isSkuBased?: boolean;
  skuConfigs?: Array<SampleBomSkuConfigDto>;
  totalDemandQty?: number;
  isReady?: boolean;
  readySource?: string;
  hasMaterialRequests?: boolean;
  completedRequestCount?: number;
  totalRequestCount?: number;
  remark?: string;
}
