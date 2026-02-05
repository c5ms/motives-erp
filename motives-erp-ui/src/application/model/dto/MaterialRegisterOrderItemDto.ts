export default interface MaterialRegisterOrderItemDto {
  id?: number;
  specification?: string;
  color?: string;
  colorEn?: string;
  price?: number;
  specialPrice?: boolean;
  exclusivePrice?: boolean;
  internalArticle?: string;
  materialId?: number;
}
