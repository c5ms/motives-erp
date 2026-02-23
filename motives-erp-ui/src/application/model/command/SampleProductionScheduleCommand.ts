export interface SampleProductionScheduleCommand {
  sampleOrderId: number;
  factoryId?: number;
  requiredDeliveryDate?: string | null;
}
