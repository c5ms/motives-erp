import {createApp} from 'vue'
import ElementPlus from 'element-plus'
import application from "@/application/AppDescriptor.ts";
import App from "@/application/App.vue";

createApp(App)
  .use(application)
  .use(ElementPlus)
  .mount('#app')
