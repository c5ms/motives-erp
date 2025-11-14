interface ImportMetaEnv {
  readonly VITE_AJAX_BASE_URL: string
  readonly VITE_AJAX_TIMEOUT: number
  readonly PROD: boolean
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
