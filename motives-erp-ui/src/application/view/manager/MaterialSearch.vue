<template>
  <app-page v-loading="loading" class="material-search">
    <!-- 搜索框区域 -->
    <div :class="['search-header', { 'searched': hasSearched }]">
      <div class="search-box-wrapper">
        <div v-if="!hasSearched" class="search-logo">
          <span class="logo-text">物料搜索</span>
        </div>
        <div class="search-input-wrapper">
          <input
            v-model="keyword"
            autofocus
            class="search-input"
            placeholder="请输入搜索关键词"
            type="text"
            @input="handleInput"
            @keyup.enter="handleSearch"/>
          <button class="search-button" @click="handleSearch">
            <el-icon>
              <Search/>
            </el-icon>
          </button>
        </div>
      </div>
    </div>

    <!-- 搜索结果区域 -->
    <div v-if="hasSearched" class="search-results">
      <!-- 结果统计 -->
      <div class="result-stats">
        找到相关结果约 <span class="result-count">{{ total }}</span> 个
      </div>

      <!-- 结果列表 -->
      <div v-if="hits.length === 0" class="no-results">
        <div class="no-results-text">未找到相关结果</div>
        <div class="no-results-suggest">请尝试使用其他关键词搜索</div>
      </div>

      <div v-else class="result-list">
        <div
          v-for="hit in hits"
          :key="hit._id"
          class="result-item"
          @click="handleSelectMaterial(hit)">
          <!-- 标题 -->
          <div class="result-title">
            <span v-if="getHighlightText(hit, 'name')" class="title-link" v-html="getHighlightText(hit, 'name')"></span>
            <span v-else class="title-link">{{ hit._source.name || '未命名物料' }}</span>
            <span class="result-id">#{{ hit._source.id }}</span>
          </div>

          <!-- 摘要/描述 -->
          <div class="result-abstract">
            <template v-if="getHighlightText(hit, 'invoiceName')">
              <span class="abstract-label">开票品名：</span>
              <span class="abstract-text" v-html="getHighlightText(hit, 'invoiceName')"></span>
            </template>
            <template v-else-if="getHighlightText(hit, 'technique')">
              <span class="abstract-label">加工方式：</span>
              <span class="abstract-text" v-html="getHighlightText(hit, 'technique')"></span>
            </template>
            <template v-else-if="getHighlightText(hit, 'construction')">
              <span class="abstract-label">纱织：</span>
              <span class="abstract-text" v-html="getHighlightText(hit, 'construction')"></span>
            </template>
            <template v-else-if="getHighlightText(hit, 'density')">
              <span class="abstract-label">密度：</span>
              <span class="abstract-text" v-html="getHighlightText(hit, 'density')"></span>
            </template>
            <template v-else-if="getHighlightText(hit, 'composition')">
              <span class="abstract-label">成分：</span>
              <span class="abstract-text" v-html="getHighlightText(hit, 'composition')"></span>
            </template>
            <template v-else>
              <span class="abstract-text">{{ getMaterialSummary(hit._source) }}</span>
            </template>
          </div>

          <!-- 详细信息 -->
          <div class="result-info">
            <span v-if="hit._source.supplierArticle" class="info-item">
              <span class="info-label">品号：</span>
              <span v-if="getHighlightText(hit, 'supplierArticle')" v-html="getHighlightText(hit, 'supplierArticle')"></span>
              <span v-else>{{ hit._source.supplierArticle }}</span>
            </span>
            <span v-if="hit._source.internalArticle" class="info-item">
              <span class="info-label">我司品号：</span>
              <span v-if="getHighlightText(hit, 'internalArticle')" v-html="getHighlightText(hit, 'internalArticle')"></span>
              <span v-else>{{ hit._source.internalArticle }}</span>
            </span>
            <span v-if="hit._source.customerArticle" class="info-item">
              <span class="info-label">客户品号：</span>
              <span v-if="getHighlightText(hit, 'customerArticle')" v-html="getHighlightText(hit, 'customerArticle')"></span>
              <span v-else>{{ hit._source.customerArticle }}</span>
            </span>
            <span v-if="hit._source.type" class="info-item">
              <span class="info-label">分类：</span>
              <app-dict-render
                v-if="hit._source.category === MaterialCategory.FABRIC.name"
                :dictionary="bizDictionary.FabricType"
                :value="hit._source.type"
                plain/>
              <app-dict-render
                v-else-if="hit._source.category === MaterialCategory.ACCESSORY.name"
                :dictionary="bizDictionary.AccessoryType"
                :value="hit._source.type"
                plain/>
              <span v-else>{{ hit._source.type }}</span>
            </span>
            <span v-if="hit._source.supplier" class="info-item">
              <span class="info-label">供应商：</span>
              <span>{{ hit._source.supplier?.shortName || hit._source.supplier?.name || '-' }}</span>
            </span>
            <span v-if="hit._source.purchasePrice" class="info-item price-item">
              <span class="info-label">价格：</span>
              <span class="price-value">{{ utils.formatter.number(parseFloat(hit._source.purchasePrice || '0'), {digits: 2}) }}</span>
              <span>{{ bizDictionary.Currency.findLabel(hit._source.purchaseCurrency!) }}</span>
              <span>/</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(hit._source.purchaseUnit!) }}</span>
            </span>
          </div>

          <!-- 额外信息 -->
          <div v-if="hit._source.color || hit._source.specification || hit._source.weight" class="result-extra">
            <span v-if="hit._source.color" class="extra-item">
              <span class="extra-label">颜色：</span>
              <span v-if="getHighlightText(hit, 'color')" v-html="getHighlightText(hit, 'color')"></span>
              <span v-else>{{ hit._source.color }}</span>
            </span>
            <span v-if="hit._source.specification" class="extra-item">
              <span class="extra-label">规格：</span>
              <span v-if="getHighlightText(hit, 'specification')" v-html="getHighlightText(hit, 'specification')"></span>
              <span v-else>{{ hit._source.specification }}</span>
            </span>
            <span v-if="hit._source.weight" class="extra-item">
              <span class="extra-label">克重：</span>
              <span>{{ hit._source.weight }}</span>
            </span>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="hits.length > 0" class="pagination-wrapper">
        <div class="pagination">
          <button
            v-for="page in getPageNumbers()"
            :key="page"
            :class="['page-button', { 'active': page === currentPage, 'ellipsis': page === '...' }]"
            @click="page !== '...' && handlePageChange(page as number)">
            {{ page }}
          </button>
          <button
            v-if="currentPage < getTotalPages()"
            class="page-button next-button"
            @click="handlePageChange(currentPage + 1)">
            下一页
          </button>
        </div>
      </div>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {ref} from 'vue';
import {Search} from '@element-plus/icons-vue';
import AppPage from '@/framework/component/AppPage.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import type MaterialDto from '@/application/model/dto/MaterialDto.ts';
import bizDictionary from '@/application/model/dictionary/BizDictionary.ts';
import MaterialCategory from '@/application/model/enums/MaterialCategory.ts';
import utils from '@/framework/util/utils.ts';

interface MaterialSearchHit {
  _id: string;
  _score: number;
  _source: MaterialDto;
  highlight?: {
    [key: string]: string[];
  };
}

interface MaterialSearchResult {
  total: number;
  hits: MaterialSearchHit[];
}

const search = async (keyword: string, pageNumber: number, pageSize: number): Promise<MaterialSearchResult> => {
  const params = new URLSearchParams({
    keyword,
    pageNumber: pageNumber.toString(),
    pageSize: pageSize.toString()
  });
  const response = await fetch(`http://127.0.0.1:8000/search/materials?${params.toString()}`);
  if (!response.ok) {
    throw new Error(`搜索失败: ${response.statusText}`);
  }
  return await response.json();
};

const keyword = ref('');
const loading = ref(false);
const hasSearched = ref(false);
const total = ref(0);
const hits = ref<MaterialSearchHit[]>([]);
const currentPage = ref(1);
const pageSize = ref(10);

const getHighlightText = (hit: MaterialSearchHit, field: string): string | null => {
  if (!hit.highlight || !hit.highlight[field]) {
    return null;
  }
  return hit.highlight[field][0] || null;
};

const getMaterialSummary = (source: MaterialDto): string => {
  const parts: string[] = [];
  if (source.invoiceName) parts.push(`开票品名：${source.invoiceName}`);
  if (source.technique) parts.push(`加工方式：${source.technique}`);
  if (source.construction) parts.push(`纱织：${source.construction}`);
  if (source.density) parts.push(`密度：${source.density}`);
  if (source.composition) parts.push(`成分：${source.composition}`);
  return parts.join(' | ') || '暂无描述';
};

const getTotalPages = (): number => {
  return Math.ceil(total.value / pageSize.value);
};

const getPageNumbers = (): (number | string)[] => {
  const totalPages = getTotalPages();
  const pages: (number | string)[] = [];

  if (totalPages <= 7) {
    for (let i = 1; i <= totalPages; i++) {
      pages.push(i);
    }
  } else {
    if (currentPage.value <= 3) {
      for (let i = 1; i <= 5; i++) {
        pages.push(i);
      }
      pages.push('...');
      pages.push(totalPages);
    } else if (currentPage.value >= totalPages - 2) {
      pages.push(1);
      pages.push('...');
      for (let i = totalPages - 4; i <= totalPages; i++) {
        pages.push(i);
      }
    } else {
      pages.push(1);
      pages.push('...');
      for (let i = currentPage.value - 1; i <= currentPage.value + 1; i++) {
        pages.push(i);
      }
      pages.push('...');
      pages.push(totalPages);
    }
  }

  return pages;
};

const handleSearch = async () => {
  if (!keyword.value.trim()) {
    return;
  }

  loading.value = true;
  try {
    currentPage.value = 1;
    const result = await search(keyword.value.trim(), currentPage.value, pageSize.value);
    total.value = result.total;
    hits.value = result.hits;
    hasSearched.value = true;
  } catch (error) {
    console.error('搜索失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleInput = () => {
  if (!keyword.value.trim() && hasSearched.value) {
    handleClear();
  }
};

const handleClear = () => {
  keyword.value = '';
  hits.value = [];
  total.value = 0;
  hasSearched.value = false;
  currentPage.value = 1;
};

const handlePageChange = async (page: number) => {
  if (page < 1 || page > getTotalPages()) {
    return;
  }
  currentPage.value = page;
  loading.value = true;
  try {
    const result = await search(keyword.value.trim(), currentPage.value, pageSize.value);
    hits.value = result.hits;
    window.scrollTo({top: 0, behavior: 'smooth'});
  } catch (error) {
    console.error('搜索失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleSelectMaterial = (hit: MaterialSearchHit) => {
  console.log('选中物料:', hit._source);
};
</script>

<style scoped>
.material-search {
  background-color: #f5f5f5;
  min-height: 100vh;
}

/* 搜索框区域 */
.search-header {
  background-color: #fff;
  padding: 20px 0;
  border-bottom: 1px solid #e4e4e4;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-header.searched {
  padding: 10px 0;
}

.search-box-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.search-logo {
  text-align: center;
  margin-bottom: 30px;
}

.logo-text {
  font-size: 36px;
  font-weight: 400;
  color: #3385ff;
  letter-spacing: 2px;
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  max-width: 600px;
  margin: 0 auto;
  border: 2px solid #3385ff;
  border-radius: 10px;
  background: #fff;
  overflow: hidden;
}

.search-input {
  flex: 1;
  height: 44px;
  padding: 0 16px;
  border: none;
  outline: none;
  font-size: 16px;
  color: #333;
}

.search-input::placeholder {
  color: #999;
}

.search-button {
  width: 100px;
  height: 44px;
  background: #3385ff;
  border: none;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: background 0.2s;
}

.search-button:hover {
  background: #2d78f0;
}

.search-header.searched .search-input-wrapper {
  max-width: 800px;
  border-color: #b6b6b6;
}

.search-header.searched .search-button {
  background: #3385ff;
}

/* 搜索结果区域 */
.search-results {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background: #fff;
  min-height: calc(100vh - 100px);
}

.result-stats {
  color: #999;
  font-size: 13px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e4e4;
}

.result-count {
  color: #3385ff;
  font-weight: 500;
}

/* 结果列表 */
.result-list {
  margin-bottom: 40px;
}

.result-item {
  padding: 20px 0;
  border-bottom: 1px solid #e4e4e4;
  cursor: pointer;
  transition: background 0.2s;
}

.result-item:hover {
  background-color: #fafafa;
  margin: 0 -20px;
  padding-left: 20px;
  padding-right: 20px;
}

.result-title {
  margin-bottom: 8px;
  line-height: 1.5;
}

.title-link {
  font-size: 18px;
  color: #3385ff;
  text-decoration: none;
  cursor: pointer;
  font-weight: 400;
}

.title-link:hover {
  text-decoration: underline;
}

.result-id {
  color: #999;
  font-size: 12px;
  margin-left: 8px;
  font-weight: normal;
}

.result-abstract {
  margin-bottom: 8px;
  line-height: 1.6;
  color: #333;
  font-size: 14px;
}

.abstract-label {
  color: #666;
  margin-right: 4px;
}

.abstract-text {
  color: #333;
}

.result-info {
  margin-top: 8px;
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.info-item {
  margin-right: 20px;
  display: inline-block;
}

.info-label {
  color: #999;
  margin-right: 4px;
}

.price-item {
  color: #ff6600;
}

.price-value {
  font-weight: 500;
  margin-right: 4px;
}

.result-extra {
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.extra-item {
  margin-right: 15px;
}

.extra-label {
  margin-right: 4px;
}

/* 无结果 */
.no-results {
  text-align: center;
  padding: 80px 20px;
}

.no-results-text {
  font-size: 18px;
  color: #666;
  margin-bottom: 10px;
}

.no-results-suggest {
  font-size: 14px;
  color: #999;
}

/* 分页 */
.pagination-wrapper {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #e4e4e4;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.page-button {
  min-width: 36px;
  height: 36px;
  padding: 0 12px;
  border: 1px solid #d0d0d0;
  background: #fff;
  color: #333;
  cursor: pointer;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-button:hover:not(.ellipsis):not(.active) {
  border-color: #3385ff;
  color: #3385ff;
}

.page-button.active {
  background: #3385ff;
  border-color: #3385ff;
  color: #fff;
  cursor: default;
}

.page-button.ellipsis {
  border: none;
  cursor: default;
  background: transparent;
}

.next-button {
  min-width: 60px;
}

/* 高亮样式 */
:deep(mark) {
  background-color: #fff3cd;
  color: #856404;
  padding: 0 2px;
  font-weight: 500;
}
</style>
