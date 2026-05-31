<template>
  <div class="notice-page">
    <el-tabs v-model="activeTab" @tab-change="loadData">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="公告" name="announcement">
        <template #label>
          <span>公告 <el-badge :value="3" :max="99" type="warning" /></span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="新闻" name="news" />
      <el-tab-pane label="系统消息" name="system" />
    </el-tabs>

    <el-card shadow="hover" style="margin-top: 16px">
      <div class="notice-list">
        <div
          v-for="item in noticeList"
          :key="item.id"
          class="notice-item"
          :class="{ unread: !item.read }"
          @click="readNotice(item)"
        >
          <div class="notice-left">
            <el-tag v-if="item.top" type="warning" size="small" effect="dark">置顶</el-tag>
            <el-tag v-else :type="typeTagMap[item.type]" size="small">{{ typeNameMap[item.type] }}</el-tag>
            <span class="notice-title">{{ item.title }}</span>
            <span v-if="!item.read" class="unread-dot"></span>
          </div>
          <div class="notice-right">
            <span class="notice-date">{{ item.date }}</span>
            <el-button v-if="!item.read" text type="primary" size="small">标为已读</el-button>
          </div>
        </div>
      </div>

      <el-pagination
        style="margin-top: 20px; justify-content: flex-end"
        background
        layout="total, prev, pager, next"
        :total="30"
        :page-size="10"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activeTab = ref('all')

const typeNameMap = { announcement: '公告', news: '新闻', system: '系统' }
const typeTagMap = { announcement: 'warning', news: 'success', system: 'info' }

const noticeList = ref([
  { id: 1, title: '关于端午节放假安排的通知', type: 'announcement', top: true, read: false, date: '2026-05-28' },
  { id: 2, title: '2026 年度体检预约通知', type: 'announcement', top: true, read: false, date: '2026-05-25' },
  { id: 3, title: '企业门户系统正式上线公告', type: 'announcement', top: false, read: true, date: '2026-05-20' },
  { id: 4, title: '公司年度运动会报名通知', type: 'news', top: false, read: false, date: '2026-05-22' },
  { id: 5, title: '技术分享会：微前端架构实践', type: 'news', top: false, read: true, date: '2026-05-18' },
  { id: 6, title: '系统维护通知：5月31日凌晨升级', type: 'system', top: false, read: false, date: '2026-05-27' },
  { id: 7, title: '您的密码即将过期，请及时修改', type: 'system', top: false, read: true, date: '2026-05-15' }
])

function loadData() { /* TODO: 调用 API */ }

function readNotice(item) {
  item.read = true
}
</script>

<style scoped lang="scss">
.notice-list {
  .notice-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 14px 0;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;

    &:last-child { border-bottom: none; }

    &.unread .notice-title { font-weight: 500; }

    .notice-left {
      display: flex;
      align-items: center;
      gap: 10px;
      flex: 1;

      .notice-title {
        font-size: 14px;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .unread-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: #f56c6c;
        flex-shrink: 0;
      }
    }

    .notice-right {
      display: flex;
      align-items: center;
      gap: 12px;

      .notice-date {
        font-size: 12px;
        color: #999;
      }
    }
  }
}
</style>
