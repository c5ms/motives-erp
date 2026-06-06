export interface SysFileDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  name?: string;
  size?: number;
  extension?: string;
  category?: string;
  bizId?: number;
  contentType?: string;
  hash?: string;
  originalName?: string;
  fileType?: string;
  displayName?: string;
}
