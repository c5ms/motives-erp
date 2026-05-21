export interface SampleGarmentInboundCompleteCommand {
  id?: number;
  items?: Array<Item>;
}

export interface Item {
  lineId?: number;
  locationRemark?: string;
}
