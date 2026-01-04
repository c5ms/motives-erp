type StatusEnum = { name: string } | string;
type StatusRange = Array<{ name: string }> | string[];

export function isStatusIn(status: any, range: StatusRange): boolean {
  if (!status || !range || range.length === 0) return false;
  return range.some(item => {
    const itemName = typeof item === 'string' ? item : item.name;
    return itemName === status;
  });
}

export function isStatusOut(status: any, range: StatusRange): boolean {
  if (!status || !range || range.length === 0) return true;
  return range.every(item => {
    const itemName = typeof item === 'string' ? item : item.name;
    return itemName !== status;
  });
}

export function isStatusEqual(status: any, target: StatusEnum): boolean {
  if (!status || !target) return false;
  const targetName = typeof target === 'string' ? target : target.name;
  return status === targetName;
}

export function allTrue(rs: Array<boolean>): boolean {
  if (!rs || rs.length === 0) return false;
  return rs.every(item => item);
}

export function allFalse(rs: Array<boolean>): boolean {
  if (!rs || rs.length === 0) return true;
  return rs.every(item => !item);
}

export function anyTrue(rs: Array<boolean>): boolean {
  if (!rs || rs.length === 0) return false;
  return rs.some(item => item);
}

export function anyFalse(rs: Array<boolean>): boolean {
  if (!rs || rs.length === 0) return false;
  return rs.some(item => !item);
}

export function not(value: boolean): boolean {
  return !value;
}

export function isEmpty(value: any): boolean {
  if (value === null || value === undefined) return true;
  if (typeof value === 'string') return value.trim().length === 0;
  if (Array.isArray(value)) return value.length === 0;
  if (typeof value === 'object') return Object.keys(value).length === 0;
  return false;
}

export function isNotEmpty(value: any): boolean {
  return !isEmpty(value);
}

export function isNull(value: any): boolean {
  return value === null;
}

export function isUndefined(value: any): boolean {
  return value === undefined;
}

export function hasValue(value: any): boolean {
  return value !== null && value !== undefined && value !== '';
}

export function isBlank(value: any): boolean {
  if (value === null || value === undefined) return true;
  if (typeof value === 'string') return value.trim().length === 0;
  return false;
}

export function isNotBlank(value: any): boolean {
  return !isBlank(value);
}

export function isPositive(value: number | null | undefined): boolean {
  return typeof value === 'number' && value > 0;
}

export function isNegative(value: number | null | undefined): boolean {
  return typeof value === 'number' && value < 0;
}

export function isZero(value: number | null | undefined): boolean {
  return typeof value === 'number' && value === 0;
}

export function isPositiveOrZero(value: number | null | undefined): boolean {
  return typeof value === 'number' && value >= 0;
}

export function isNegativeOrZero(value: number | null | undefined): boolean {
  return typeof value === 'number' && value <= 0;
}

export function isInRange(value: number | null | undefined, min: number, max: number): boolean {
  if (typeof value !== 'number') return false;
  return value >= min && value <= max;
}

export function isGreaterThan(value: number | null | undefined, target: number): boolean {
  return typeof value === 'number' && value > target;
}

export function isLessThan(value: number | null | undefined, target: number): boolean {
  return typeof value === 'number' && value < target;
}

export function isGreaterThanOrEqual(value: number | null | undefined, target: number): boolean {
  return typeof value === 'number' && value >= target;
}

export function isLessThanOrEqual(value: number | null | undefined, target: number): boolean {
  return typeof value === 'number' && value <= target;
}

export function isEmptyArray(value: any): boolean {
  return Array.isArray(value) && value.length === 0;
}

export function isNotEmptyArray(value: any): boolean {
  return Array.isArray(value) && value.length > 0;
}

export function hasItems(value: any, minCount: number = 1): boolean {
  return Array.isArray(value) && value.length >= minCount;
}

export function arrayLength(value: any, length: number): boolean {
  return Array.isArray(value) && value.length === length;
}

export function isEmptyObject(value: any): boolean {
  return typeof value === 'object' && value !== null && !Array.isArray(value) && Object.keys(value).length === 0;
}

export function hasProperty(obj: any, property: string): boolean {
  return obj !== null && obj !== undefined && typeof obj === 'object' && property in obj;
}

export function hasPropertyValue(obj: any, property: string): boolean {
  return hasProperty(obj, property) && hasValue(obj[property]);
}

export function isNew(id: any): boolean {
  return id === null || id === undefined || id === '';
}

export function isExisting(id: any): boolean {
  return !isNew(id);
}

export function matches(value: string | null | undefined, pattern: RegExp | string): boolean {
  if (!value || typeof value !== 'string') return false;
  const regex = typeof pattern === 'string' ? new RegExp(pattern) : pattern;
  return regex.test(value);
}

export function hasLength(value: string | any[] | null | undefined, length: number): boolean {
  if (value === null || value === undefined) return false;
  if (typeof value === 'string' || Array.isArray(value)) {
    return value.length === length;
  }
  return false;
}

export function hasMinLength(value: string | any[] | null | undefined, minLength: number): boolean {
  if (value === null || value === undefined) return false;
  if (typeof value === 'string' || Array.isArray(value)) {
    return value.length >= minLength;
  }
  return false;
}

export function hasMaxLength(value: string | any[] | null | undefined, maxLength: number): boolean {
  if (value === null || value === undefined) return false;
  if (typeof value === 'string' || Array.isArray(value)) {
    return value.length <= maxLength;
  }
  return false;
}

export function combine(...conditions: boolean[]): boolean {
  return allTrue(conditions);
}

export function combineOr(...conditions: boolean[]): boolean {
  return anyTrue(conditions);
}

export function combineNot(...conditions: boolean[]): boolean {
  return allFalse(conditions);
}
