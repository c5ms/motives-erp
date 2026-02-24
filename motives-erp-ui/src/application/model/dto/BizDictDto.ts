export interface BizDictDto {
  id?: number;
  dictionary?: string;
  code?: string;
  label?: string;
  description?: string;
  extension?: Record<string, any><String, String>;
  status?: string;
}