export default interface BizDictDto {
  id?: number;
  dictionary?: string;
  code?: string;
  label?: string;
  description?: string;
  extension?: Record<string, string>;
  status?: string;
}

