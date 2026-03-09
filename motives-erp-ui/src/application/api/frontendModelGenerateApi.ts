import client from "@/framework/util/apiClient.ts";

const frontendModelGenerateApi = {
  generate(outputDir?: string) {
    return client.post<{ generated: string[] }>("dev.frontendModel.generate", null, { params: { outputDir } });
  },
};

export default frontendModelGenerateApi;
