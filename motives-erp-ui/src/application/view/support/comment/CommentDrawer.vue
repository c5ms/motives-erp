<template>
  <el-drawer
    v-model="visible"
    :title="drawerTitle"
    append-to-body
    direction="rtl"
    size="480px"
    @close="handleClose"
  >
    <div v-if="businessType && businessId != null" class="flex h-full flex-col overflow-hidden">
      <div class="flex-shrink-0 border-b border-gray-100 pb-5 pt-1">
        <div class="comment-input-card">
          <div class="comment-input-label">发表评论</div>
          <el-input
            v-model="newContent"
            :autosize="{ minRows: 5, maxRows: 12 }"
            maxlength="2000"
            placeholder="输入评论内容，支持多行..."
            show-word-limit
            type="textarea"
            class="comment-textarea"
          />
          <div class="comment-input-footer">
            <div class="comment-input-options">
              <span class="comment-input-options-label">重要程度</span>
              <el-radio-group v-model="newIsImportant" size="small">
                <el-radio value="NORMAL">普通</el-radio>
                <el-radio value="IMPORTANT">重要</el-radio>
              </el-radio-group>
            </div>
            <el-button :loading="submitLoading" type="primary" @click="submitComment">发送</el-button>
          </div>
        </div>
      </div>
      <div
        ref="listRef"
        class="flex-1 overflow-y-auto py-3"
        @scroll="onListScroll"
      >
        <div v-if="loading && items.length === 0" class="py-4 text-center text-gray-400">加载中...</div>
        <div v-else-if="items.length === 0" class="py-4 text-center text-gray-400">暂无评论</div>
        <div v-else class="space-y-4">
          <div v-for="node in commentTree" :key="node.item.id" class="comment-thread">
            <div
              :class="node.item.isImportant === 'IMPORTANT' ? 'border-amber-300 bg-amber-50/80' : 'border-gray-200 bg-gray-50/50'"
              class="comment-thread-root rounded-lg border p-3"
            >
              <div class="flex items-start gap-2">
                <el-avatar v-if="node.item.createByAvatar" :size="36" :src="node.item.createByAvatar"/>
                <el-avatar v-else :size="36">
                  <span class="text-gray-500">{{ (node.item.createByName || '未知用户').charAt(0) }}</span>
                </el-avatar>
                <div class="min-w-0 flex-1">
                  <div class="flex items-center justify-between gap-2 flex-wrap">
                    <div class="flex items-center gap-2 flex-wrap">
                      <span class="font-medium text-gray-800">{{ node.item.createByName || '未知用户' }}</span>
                      <el-tag size="small" type="primary" effect="plain">评论</el-tag>
                      <el-tag v-if="node.item.isImportant === 'IMPORTANT'" size="small" type="warning">重要</el-tag>
                    </div>
                    <div class="flex flex-shrink-0 gap-1">
                      <el-button link size="small" type="primary" @click="startReply(node.item)">回复</el-button>
                      <el-button link size="small" type="danger" @click="deleteComment(node.item)">删除</el-button>
                    </div>
                  </div>
                  <p class="mt-1 whitespace-pre-wrap text-gray-800">{{ node.item.content }}</p>
                  <div class="mt-1 text-xs text-gray-400">{{ formatTime(node.item.createAt) }}</div>
                </div>
              </div>
              <div v-if="replyingId === node.item.id" class="mt-3 border-t border-gray-100 pt-3">
                <el-input v-model="replyContent" :rows="2" placeholder="回复内容" type="textarea"/>
                <div class="mt-2 flex gap-2">
                  <el-button size="small" @click="cancelReply">取消</el-button>
                  <el-button :loading="replyLoading" size="small" type="primary" @click="submitReply(node.item)">发送</el-button>
                </div>
              </div>
            </div>
            <div v-if="node.children.length > 0" class="comment-thread-replies mt-2 ml-4 border-l-2 border-gray-200 pl-4">
              <div class="mb-1.5 text-xs font-medium text-gray-400">回复 ({{ node.children.length }})</div>
              <div class="space-y-2">
                <div
                  v-for="child in node.children"
                  :key="child.id"
                  :class="child.isImportant === 'IMPORTANT' ? 'border-amber-200 bg-amber-50/60' : 'border-gray-100 bg-white'"
                  class="rounded-md border py-2 pl-3 pr-2 text-sm"
                >
                  <div class="flex items-start gap-2">
                    <el-avatar v-if="child.createByAvatar" :size="28" :src="child.createByAvatar"/>
                    <el-avatar v-else :size="28">
                      <span class="text-gray-500 text-xs">{{ (child.createByName || '未知用户').charAt(0) }}</span>
                    </el-avatar>
                    <div class="min-w-0 flex-1">
                      <div class="flex items-center justify-between gap-2 flex-wrap">
                        <div class="flex items-center gap-2 flex-wrap">
                          <span class="font-medium text-gray-700">{{ child.createByName || '未知用户' }}</span>
                          <el-tag size="small" type="info" effect="plain">回复</el-tag>
                          <el-tag v-if="child.isImportant === 'IMPORTANT'" size="small" type="warning">重要</el-tag>
                        </div>
                        <el-button link size="small" type="danger" @click="deleteComment(child)">删除</el-button>
                      </div>
                      <p class="mt-0.5 whitespace-pre-wrap text-gray-700">{{ child.content }}</p>
                      <div class="mt-0.5 text-xs text-gray-400">{{ formatTime(child.createAt) }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-if="loadingMore" class="py-2 text-center text-xs text-gray-400">加载更多...</div>
        <div v-else-if="hasMore && items.length > 0" class="py-2 text-center text-xs text-gray-400">上滑加载更多</div>
      </div>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import commentApi from "@/application/api/commentApi.ts";
import type CommentDto from "@/application/model/dto/CommentDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";

const PAGE_SIZE = 15;

const props = withDefaults(
  defineProps<{
    modelValue: boolean;
    businessType: import("@/application/model/enums/CommentBusinessType").CommentBusinessTypeValue | "";
    businessId: number | null;
    title?: string;
  }>(),
  { title: "评论" }
);

const emits = defineEmits<{
  "update:modelValue": [value: boolean];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emits("update:modelValue", v)
});

const drawerTitle = computed(() => {
  return props.title || "评论";
});

const listRef = ref<HTMLElement | null>(null);
const items = ref<CommentDto[]>([]);
const total = ref(0);
const page = ref(0);
const loading = ref(false);
const loadingMore = ref(false);
const submitLoading = ref(false);
const replyLoading = ref(false);
const newContent = ref("");
const newIsImportant = ref<import("@/application/model/enums/CommentImportance").CommentImportanceValue>("NORMAL");
const replyingId = ref<number | null>(null);
const replyContent = ref("");

const hasMore = computed(() => items.value.length < total.value);

interface CommentNode {
  item: CommentDto;
  children: CommentDto[];
}

const commentTree = computed<CommentNode[]>(() => {
  const list = items.value;
  const roots = list.filter(c => c.parentId === 0 || c.parentId == null);
  const byParent = new Map<number, CommentDto[]>();
  for (const c of list) {
    if (c.parentId != null && c.parentId > 0) {
      const arr = byParent.get(c.parentId) ?? [];
      arr.push(c);
      byParent.set(c.parentId, arr);
    }
  }
  const sortByTimeDesc = (a: CommentDto, b: CommentDto) => (b.createAt || "").localeCompare(a.createAt || "");
  return roots.sort(sortByTimeDesc).map(r => ({
    item: r,
    children: (byParent.get(r.id!) ?? []).sort(sortByTimeDesc)
  }));
});

function formatTime(s?: string) {
  if (!s) return "";
  return utils.formatter.date(s, SystemFormats.datetime);
}

async function loadPage(isMore: boolean) {
  if (!props.businessType || props.businessId == null) return;
  const nextPage = isMore ? page.value : 0;
  if (nextPage === 0) {
    loading.value = true;
  } else {
    loadingMore.value = true;
  }
  try {
    const res = await commentApi.query(
      { businessType: props.businessType, businessId: props.businessId },
      { page: nextPage, size: PAGE_SIZE }
    );
    total.value = res.total;
    const list = res.items || [];
    if (nextPage === 0) {
      items.value = list;
      page.value = 0;
    } else {
      items.value = [...items.value, ...list];
    }
    page.value = nextPage + 1;
  } catch (e) {
    Notifier.messageError((e as Error).message || "加载评论失败");
  } finally {
    loading.value = false;
    loadingMore.value = false;
  }
}

function onListScroll() {
  const el = listRef.value;
  if (!el || !hasMore.value || loadingMore.value) return;
  const { scrollTop, clientHeight, scrollHeight } = el;
  if (scrollTop + clientHeight >= scrollHeight - 80) {
    loadPage(true);
  }
}

async function submitComment() {
  const content = newContent.value?.trim();
  if (!content || !props.businessType || props.businessId == null) {
    Notifier.messageWarning("请输入评论内容");
    return;
  }
  submitLoading.value = true;
  try {
    await commentApi.save({
      businessType: props.businessType,
      businessId: props.businessId,
      parentId: 0,
      level: "COMMENT",
      content,
      isImportant: newIsImportant.value
    });
    newContent.value = "";
    Notifier.messageSuccess("已发送");
    await loadPage(false);
  } catch (e) {
    Notifier.messageError((e as Error).message || "发送失败");
  } finally {
    submitLoading.value = false;
  }
}

function startReply(c: CommentDto) {
  replyingId.value = c.id ?? null;
  replyContent.value = "";
}

function cancelReply() {
  replyingId.value = null;
  replyContent.value = "";
}

async function submitReply(parent: CommentDto) {
  const content = replyContent.value?.trim();
  if (!content || parent.id == null) {
    Notifier.messageWarning("请输入回复内容");
    return;
  }
  replyLoading.value = true;
  try {
    await commentApi.reply({
      parentId: parent.id,
      content
    });
    cancelReply();
    Notifier.messageSuccess("已回复");
    await loadPage(false);
  } catch (e) {
    Notifier.messageError((e as Error).message || "回复失败");
  } finally {
    replyLoading.value = false;
  }
}

async function deleteComment(c: CommentDto) {
  if (c.id == null) return;
  try {
    await Notifier.messageConfirm("确定删除该评论吗？");
  } catch {
    return;
  }
  try {
    await commentApi.delete(c.id);
    Notifier.messageSuccess("已删除");
    await loadPage(false);
  } catch (e) {
    Notifier.messageError((e as Error).message || "删除失败");
  }
}

function handleClose() {
  items.value = [];
  total.value = 0;
  page.value = 0;
  newContent.value = "";
  newIsImportant.value = "NORMAL";
  cancelReply();
}

watch(
  () => [visible.value, props.businessType, props.businessId] as const,
  ([v, type, id]) => {
    if (v && type && id != null) {
      loadPage(false);
    }
  }
);
</script>

<style scoped>
.comment-input-card {
  border-radius: 10px;
  border: 1px solid var(--el-border-color-lighter);
  background: linear-gradient(to bottom, #fafbfc 0%, #f5f6f8 100%);
  padding: 16px 18px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.comment-input-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
  margin-bottom: 10px;
  letter-spacing: 0.02em;
}

.comment-textarea :deep(.el-textarea__inner) {
  border-radius: 8px;
  resize: none;
  padding: 12px 14px;
  font-size: 14px;
  line-height: 1.6;
  border-color: var(--el-border-color-lighter);
  background-color: #fff;
}

.comment-textarea :deep(.el-textarea__inner):focus {
  border-color: var(--el-color-primary-light-5);
  box-shadow: 0 0 0 2px var(--el-color-primary-light-9);
}

.comment-input-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.comment-input-options {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-input-options-label {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}
</style>
