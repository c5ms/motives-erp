import authApi from '@/application/api/authApi.ts';

export async function redirectToLogin() {
  const setting = await authApi.getDingLoginSetting();
  window.location.href = setting.url!;
  window.open(setting.url, '_self');
}

export function getDingLoginCode(): string {
  const url = new URL(window.location.href);
  return url.searchParams.get('code') as string;
}

export function isDingLoginProcessing() {
  const url = new URL(window.location.href);
  return url.searchParams.get('is_ding_login') === 'yes';
}

export function afterLogin() {
  const url = new URL(window.location.href);
  url.searchParams.delete('is_ding_login');
  url.searchParams.delete('code');
  url.searchParams.delete('authCode');
  const newSearch = url.searchParams.toString() ? `?${url.searchParams.toString()}` : '';
  const newUrl = `${window.location.pathname}${newSearch}${window.location.hash}`;
  history.replaceState(null, document.title, newUrl);
}

export default {
  redirectToLogin,
  getDingLoginCode,
  isDingLoginProcessing,
  afterLogin,
};
