import { reactive } from 'vue';
import authApi from '@/application/api/authApi.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { GroupDto } from '@/application/model/dto/GroupDto.ts';
import { Permission } from '@/framework/util/Security.ts';
import { getMetaContent, setMetaContent } from '@/framework/util/MetaTag.ts';

const APP_DEPT_CODE_META_NAME = 'app-dept-code';
const anonymousUser: AuthedUserDto = {
  id: -1,
  nick: '匿名用户',
  purchasePositionIds: [],
  permissions: ['ROLE_anonymous'],
  anonymous: true,
};

function getDeptCode(): string | null {
  return getMetaContent(APP_DEPT_CODE_META_NAME);
}

function setDeptCode(code: string): void {
  setMetaContent(APP_DEPT_CODE_META_NAME, code);
}

export class AuthStore  {
  public user: AuthedUserDto = anonymousUser;
  public deptCode: string | null = null;
  public deptScope: string[] = [];
  public groupList: GroupDto[] = [];
  public isLoading = false;

  startLoading() {
    this.isLoading = true;
  }

  finishLoading() {
    this.isLoading = false;
  }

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

  get displayGroupName() {
    const currentGroup = this.groupList.find(g => g.deptCode === this.deptCode);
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
      await this.loadGroupList();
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

  async loadGroupList() {
    try {
      this.groupList = await authApi.listGroups();
    } catch (e) {
      this.groupList = [];
    }
  }

  async switchGroup(deptCode: string) {
    try {
      this.startLoading();
      await authApi.switchGroup(deptCode);
      this.deptCode = deptCode;
      setDeptCode(deptCode);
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
      this.groupList = [];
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