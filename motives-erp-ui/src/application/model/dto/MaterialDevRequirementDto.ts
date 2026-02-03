export default interface MaterialDevRequirementDto {
  id?: number;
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
