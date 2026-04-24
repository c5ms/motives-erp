interface ImportMetaEnv {
  readonly VITE_AJAX_BASE_URL: string;
  readonly VITE_AJAX_TIMEOUT: number;
  readonly PROD: boolean;
  readonly BASE_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
