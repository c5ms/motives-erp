import {ElMessage, ElMessageBox, ElNotification} from "element-plus";

export default {

  /**
   *  消息提示
   * @param message 提示消息
   */
  messageInfo(message: string) {
    ElMessage.info({message});
  },

  /**
   * 成功消息提示
   * @param message 提示消息
   */
  messageSuccess(message: string) {
    ElMessage.success({message});
  },


  /**
   *  警告消息提示
   * @param message 提示消息
   */
  messageWarning(message: string) {
    ElMessage.warning({message});
  },


  /**
   *  错误消息提示
   * @param message 提示消息
   */
  messageError(message: string) {
    ElMessage.error({message});
  },

  /**
   * 成功消息提示
   * @param message 提示消息
   */
  notifySuccess(message: string) {
    ElNotification.success({message});
  },

  /**
   *  警告消息提示
   * @param message 提示消息
   */
  notifyWarning(message: string) {
    ElNotification.warning({message});
  },

  /**
   * 普通消息提示
   * @param message 提示消息
   */
  notifyInformation(message: string) {
    ElNotification.info({message});
  },

  /**
   *  错误消息提示
   * @param message 提示消息
   */
  notifyError(message: string) {
    ElNotification.error({message})
  },

  /**
   * 确认框提示
   * @param message
   */
  async messageConfirm(message: string) {
    if (!window.confirm(message)) {
      throw "用户取消操作"
    }
    return;

    let result;
    await ElMessageBox.confirm(message, '温馨提示',
      {
        buttonSize: "default",
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    ).then(_ => {
      result = true;
    }).catch(_ => {
      result = false;
    })
    if (!result) {
      throw new Error("操作被取消")
    }
    return result;

    // if(!window.confirm(message)){
    //   throw "用户取消操作"
    // }
  }
}


