/**
 * 功能权限定义与查询。
 * 后续可仿照 SysDictionary/BizDictionary：按模块或功能域抽离为多个 Permission 集合，再统一注册（如 PermissionRegistry），便于按应用/菜单管理具体权限。
 */

export class Permission {
  private readonly _group: string;
  private readonly _code: string;
  private readonly _label: string;

  constructor(group: string, code: string, label: string) {
    this._group = group;
    this._code = code;
    this._label = label;
  }

  static of(group: string, code: string, label: string) {
    return new Permission(group, code, label);
  }

  get group(): string {
    return this._group;
  }

  get code(): string {
    return this._code;
  }

  get label(): string {
    return this._label;
  }
}


export interface UserDetails {
  identification?: Identification;
  userId: string;
  nickName: string;
  avatar?: string;
  permissions: string[];
  anonymous: boolean;
}

export interface Identification {
  type: string;
  identifier: string;
}