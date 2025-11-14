<template>
  <div>
    {{ props.user?.realName }} [{{ props.user?.username }}]
  </div>
</template>

<script setup lang="ts">

import type {User} from "@/application/api/userApi.ts";

const props = defineProps<{
  user: User
}>()
</script>
