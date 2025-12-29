import authApi from "@/application/api/authApi.ts";

export async function redirectToLogin() {
  const setting = await authApi.getDingLoginSetting()
  window.location.href = setting.url!;
  const sessionKey='redirect_for:' + setting.id;
  window.sessionStorage.setItem(sessionKey, window.location.href)
  window.open(setting.url, "_self")
}

export function getDingLoginCode(): string {
  const url = new URL(window.location.href);
  return url.searchParams.get('code') as string
}

export function isDingLoginProcessing() {
  const url = new URL(window.location.href);
  return url.searchParams.get('is_ding_login') === 'yes';
}

export function afterLogin() {
  const url = new URL(window.location.href);
  const sessionKey='redirect_for:' + url.searchParams.get('ding_login_id');
  url.searchParams.delete('is_ding_login');
  url.searchParams.delete('code');
  url.searchParams.delete('authCode');
  url.searchParams.delete('ding_login_id');
  const newSearch = url.searchParams.toString() ? `?${url.searchParams.toString()}` : '';
  const newUrl = `${window.location.pathname}${newSearch}${window.location.hash}`;
  const sessionUrl = window.sessionStorage.getItem(sessionKey)
  window.sessionStorage.removeItem(sessionKey)
  window.location.href = sessionUrl ? sessionUrl : newUrl;
}


export default {
  redirectToLogin,
  getDingLoginCode,
  isDingLoginProcessing,
  afterLogin
}
