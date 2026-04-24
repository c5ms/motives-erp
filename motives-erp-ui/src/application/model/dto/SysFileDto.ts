export interface SysFileDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  name?: string;
  size?: number;
  extension?: string;
  root?: string;
  directory?: string;
  contentType?: string;
  storePath?: string;
  path?: string;
  hash?: string;
  originalName?: string;
}
