/**
 * 功能权限定义与查询。
 * 后续可仿照 SysDictionary/BizDictionary：按模块或功能域抽离为多个 Permission 集合，再统一注册（如 PermissionRegistry），便于按应用/菜单管理具体权限。
 */

export class Permission {
  private readonly _code: string;
  private readonly _label: string;

  constructor(code: string, label: string) {
    this._code = code;
    this._label = label;
  }

  static of(code: string, label: string) {
    return new Permission(code, label);
  }

  get code(): string {
    return this._code;
  }

  get label(): string {
    return this._label;
  }
}


export interface  Subject{
  principal: null;
  userId: string;
  nickName: string;
  authorities: any[];
  anonymous: boolean;
  createAt: string;
}
