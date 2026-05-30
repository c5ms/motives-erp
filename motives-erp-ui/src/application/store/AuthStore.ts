import { reactive } from 'vue';
import authApi from '@/application/api/authApi.ts';
import { AbstractStore } from '@/application/store/AbstractStore.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { SystemGroupDto } from '@/application/model/dto/SystemGroupDto.ts';
import { Permission } from '@/framework/util/Security.ts';
import { getDeptCode, setDeptCode } from '@/framework/util/MetaTag.ts';

const anonymousUser: AuthedUserDto = {
  id: -1,
  nick: '匿名用户',
  purchasePositionIds: [],
  permissions: ['ROLE_anonymous'],
  anonymous: true,
};

export class AuthStore extends AbstractStore {
  public user: AuthedUserDto = anonymousUser;
  public deptCode: string | null = null;
  public deptScope: string[] = [];
  public systemGroupList: SystemGroupDto[] = [];

  public hasPermission(permission: Permission) {
    return this.user.permissions?.includes(permission.code) ?? false;
  }

  public hasNoPermission(permission: Permission) {
    return !this.hasPermission(permission);
  }

  get displayName() {
    return this.user.nick;
  }

  get displayAvatar() {
    return this.user.avatar;
  }

  get displaySystemGroupName() {
    const currentGroup = this.systemGroupList.find(g => g.code === this.deptCode);
    return currentGroup?.name || '未知组织';
  }

  get userId(): number | null {
    return this.user.id ?? null;
  }

  get isAnonymous() {
    return this.user.anonymous;
  }

  async load() {
    try {
      this.startLoading();
      this.user = await authApi.current();
      await this.loadSystemGroupList();
      this.initDeptCode();
    } finally {
      this.finishLoading();
    }
  }

  initDeptCode() {
    const storedDeptCode = getDeptCode();
    const backendDeptCode = this.user.deptCode ?? null;

    this.deptScope = this.user.deptScope ?? [];

    if (backendDeptCode && this.deptScope.includes(backendDeptCode)) {
      this.deptCode = backendDeptCode;
      setDeptCode(backendDeptCode);
    } else if (storedDeptCode && this.deptScope.includes(storedDeptCode)) {
      this.deptCode = storedDeptCode;
    } else {
      this.deptCode = this.deptScope.length > 0 ? this.deptScope[0] : null;
      if (this.deptCode !== null) {
        setDeptCode(this.deptCode);
      }
    }
  }

  async loadSystemGroupList() {
    try {
      this.systemGroupList = await authApi.listSystemGroups();
    } catch (e) {
      this.systemGroupList = [];
    }
  }

  async switchSystemGroup(systemGroupCode: string) {
    try {
      this.startLoading();
      await authApi.switchSystemGroup(systemGroupCode);
      this.deptCode = systemGroupCode;
      setDeptCode(systemGroupCode);
    } finally {
      this.finishLoading();
    }
  }

  async loginByDingDing(code: string) {
    try {
      this.startLoading();
      return await authApi.loginByDingDing(code);
    } finally {
      this.finishLoading();
    }
  }

  async logout() {
    try {
      this.startLoading();
      await authApi.logout();
      this.user = anonymousUser;
      this.deptCode = null;
      this.deptScope = [];
      this.systemGroupList = [];
      setDeptCode('');
    } finally {
      this.finishLoading();
    }
  }
}

const authentication = reactive(new AuthStore()) as AuthStore;

export function useAuthentication() {
  return authentication;
}
