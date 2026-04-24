import client from '@/framework/util/apiClient';

const frontendModelGenerateApi = {
  generate(outputDir?: string) {
    return client.post<{ generated: string[] }>(`dev.frontendModel.generate?outputDir=${outputDir || ''}`);
  },
};

export default frontendModelGenerateApi;
