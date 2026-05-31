import { reactive } from 'vue';
import authApi from '@/application/api/authApi.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { GroupDto } from '@/application/model/dto/GroupDto.ts';
import { Permission } from '@/framework/util/Security.ts';
import { getMetaContent, setMetaContent } from '@/framework/util/MetaTag.ts';

const APP_GROUP_CODE_META_NAME = 'app-group-code';
const anonymousUser: AuthedUserDto = {
  id: -1,
  nick: '匿名用户',
  purchasePositionIds: [],
  permissions: ['ROLE_anonymous'],
  anonymous: true,
};

function getGroupCode(): string | null {
  return getMetaContent(APP_GROUP_CODE_META_NAME);
}

function setGroupCode(code: string): void {
  setMetaContent(APP_GROUP_CODE_META_NAME, code);
}

export class AuthStore  {
  public user: AuthedUserDto = anonymousUser;
  public groupCode: string | null = null;
  public groupScope: string[] = [];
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
    const currentGroup = this.groupList.find(g => g.deptCode === this.groupCode);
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
      this.initGroupCode();
    } finally {
      this.finishLoading();
    }
  }

  initGroupCode() {
    const storedGroupCode = getGroupCode();
    const backendGroupCode = this.user.groupCode ?? null;

    this.groupScope = this.user.groupScope ?? [];

    if (backendGroupCode && this.groupScope.includes(backendGroupCode)) {
      this.groupCode = backendGroupCode;
      setGroupCode(backendGroupCode);
    } else if (storedGroupCode && this.groupScope.includes(storedGroupCode)) {
      this.groupCode = storedGroupCode;
    } else {
      this.groupCode = this.groupScope.length > 0 ? this.groupScope[0] : null;
      if (this.groupCode !== null) {
        setGroupCode(this.groupCode);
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

  async switchGroup(groupCode: string) {
    try {
      this.startLoading();
      await authApi.switchGroup(groupCode);
      this.groupCode = groupCode;
      setGroupCode(groupCode);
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
      this.groupCode = null;
      this.groupScope = [];
      this.groupList = [];
      setGroupCode('');
    } finally {
      this.finishLoading();
    }
  }
}

const authentication = reactive(new AuthStore()) as AuthStore;

export function useAuthentication() {
  return authentication;
}