export interface SampleGarmentInboundDto {
  id: number;
  no: string;
  operationType: string;
  status: string;
  stockId?: number;
  stock?: any;
  qty: number;
  sampleGarmentType?: string;
  styleId?: number;
  style?: { styleNo: string; styleName: string };
  color?: string;
  size?: string;
  warehouseId?: number;
  warehouse?: { name: string };
  unitPrice?: number;
  customerId?: number;
  customer?: { shortName: string };
  composition?: string;
  remark?: string;
  createAt?: string;
  updateAt?: string;
}

export interface SampleGarmentOutboundItemDto {
  id?: number;
  outboundId?: number;
  stockId: number;
  stock?: any;
  qty: number;
}

export interface SampleGarmentBorrowItemDto {
  id?: number;
  borrowId?: number;
  stockId: number;
  stock?: any;
  borrowQty?: number;
  trackingNumber?: string;
  returnedQty?: number;
  lostQty?: number;
}

export interface SampleGarmentOutboundDto {
  id?: number;
  no?: string;
  status: string;
  items: SampleGarmentOutboundItemDto[];
  reason?: string;
  trackingNos?: string;
  completeTime?: string;
  confirmRemark?: string;
  confirmTime?: string;
  createAt?: string;
  updateAt?: string;
}

export interface SampleGarmentOutboundItemCommand {
  id?: number;
  stockId: number;
  qty: number;
}

export interface SampleGarmentOutboundCommand {
  id?: number;
  items: SampleGarmentOutboundItemCommand[];
  reason?: string;
}

export interface SampleGarmentOutboundCompleteCommand {
  id: number;
  trackingNos: string;
}

export interface SampleGarmentOutboundConfirmCommand {
  id: number;
  confirmRemark?: string;
}

export interface SampleGarmentInboundCommand {
  id?: number;
  operationType: string;
  stockId?: number;
  qty: number;
  sampleGarmentType?: string;
  styleId?: number;
  color?: string;
  size?: string;
  warehouseId?: number;
  unitPrice?: number;
  customerId?: number;
  composition?: string;
  remark?: string;
}

export interface SampleGarmentBorrowDto {
  id?: number;
  no: string;
  status: string;
  borrowQty: number;
  returnedQty: number;
  lostQty: number;
  borrower: string;
  borrowDate: string;
  borrowObject: string;
  customerId?: number;
  customer?: { shortName: string };
  factoryId?: number;
  factory?: { shortName: string };
  supplierId?: number;
  supplier?: { shortName: string };
  returnDueDate: string;
  receivedTime?: string;
  receivedRemark?: string;
  lostRemark?: string;
  reason?: string;
  createAt?: string;
  updateAt?: string;
  items?: SampleGarmentBorrowItemDto[];
}

export interface SampleGarmentBorrowItemCommand {
  id?: number;
  stockId: number;
  borrowQty?: number;
}

export interface SampleGarmentBorrowCommand {
  id?: number;
  borrowQty: number;
  borrower: string;
  borrowDate: string;
  borrowObject: string;
  customerId?: number;
  factoryId?: number;
  supplierId?: number;
  returnDueDate: string;
  reason?: string;
  items: SampleGarmentBorrowItemCommand[];
}

export interface SampleGarmentBorrowGiveBackCommand {
  borrowId: number;
  items: SampleGarmentBorrowGiveBackItemCommand[];
}

export interface SampleGarmentBorrowGiveBackItemCommand {
  itemId: number;
  returnQty: number;
  remark?: string;
}

export interface SampleGarmentBorrowLostCommand {
  borrowId: number;
  items: SampleGarmentBorrowLostItemCommand[];
}

export interface SampleGarmentBorrowLostItemCommand {
  itemId: number;
  lostQty: number;
  remark?: string;
}

export interface SampleGarmentBorrowRecordDto {
  id: number;
  borrowId: number;
  borrowNo: string;
  borrower: string;
  borrowItemId: number;
  stockId: number;
  styleNo: string;
  color: string;
  size: string;
  operationType: string;
  qty: number;
  remark?: string;
  operationTime: string;
  operatorName: string;
}

export interface SampleGarmentBorrowRecordQuery {
  borrowNoKeyword?: string;
  styleNoKeyword?: string;
  borrowerKeyword?: string;
  operationTimeFrom?: string;
  operationTimeTo?: string;
  operationType?: string;
}

export interface SampleGarmentBorrowRejectCommand {
  remark: string;
}

export interface SampleGarmentBorrowReturnCommand {
  remark: string;
}

export interface SampleGarmentBorrowExtendCommand {
  returnDueDate: string;
  remark?: string;
}

export interface SampleGarmentBorrowCompleteItemCommand {
  itemId: number;
  trackingNumber?: string;
}

export interface SampleGarmentBorrowCompleteCommand {
  borrowId: number;
  items: SampleGarmentBorrowCompleteItemCommand[];
}