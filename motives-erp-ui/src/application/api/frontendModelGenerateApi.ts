import http from "@/application/common/http.ts";

const frontendModelGenerateApi = {
  generate(outputDir?: string) {
    return http.post<{ generated: string[] }>("dev.frontendModel.generate", null, { params: { outputDir } });
  },
};

export default frontendModelGenerateApi;
