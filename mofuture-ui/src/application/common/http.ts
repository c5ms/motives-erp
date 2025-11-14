import {useApiClient} from "@/framework/util/useApiClient.ts";
import {ElMessage} from "element-plus";

const http = useApiClient()

http.onError(error => {

  if (error.isClientError) {
    ElMessage({message: error.getUserMessage(), type: 'warning',})
  }

  if (error.isServerError) {
    ElMessage({message: error.getUserMessage(), type: 'error',})
  }

  if (error.isNetworkError) {
    ElMessage({message: error.getUserMessage(), type: 'error',})
  }

})
export default http
