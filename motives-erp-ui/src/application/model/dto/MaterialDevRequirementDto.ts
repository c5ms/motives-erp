export interface MaterialDevRequirementDto {
  id?: number;
  materialName?: string;
  garmentStyle?: string;
  usePart?: string;
  factoryCountryRegion?: string;
  qualityRequirement?: string;
  priceRequirement?: string;
  colorRequirement?: string;
  quantityRequirement?: number;
  unit?: string;
  deliveryRequirement?: string;
  inspectionRequirement?: string;
  garmentPostProcess?: string;
  otherRequirement?: string;
}
