<template>
  <div id="app">
    <!-- 根据路由判断是否显示布局 -->
    <router-view v-slot="{ Component }">
      <transition name="fade">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { RouterView } from 'vue-router'
</script>

<style>
/* 重置样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  width: 100%;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial,
  'Noto Sans', sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol',
  'Noto Color Emoji';
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  font-size: 14px;
  color: var(--el-text-color-primary);
  background-color: var(--el-bg-color-page);
}

#app {
  width: 100%;
  height: 100%;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 全局Element Plus样式覆盖 */
.el-menu {
  border-right: none !important;
}

.el-sub-menu .el-menu-item {
  padding-left: 48px !important;
}

/* 去掉菜单项的hover背景色 */
.el-menu-item:hover,
.el-sub-menu__title:hover {
  background-color: transparent !important;
}

.el-menu-item.is-active {
  background-color: var(--el-color-primary-light-9) !important;
  color: var(--el-color-primary) !important;
}

/* 面包屑样式 */
.el-breadcrumb {
  line-height: 60px;
}

/* 表格样式优化 */
.el-table {
  margin-top: 16px;
}

.el-table th {
  background-color: var(--el-fill-color-light) !important;
  font-weight: 600;
}

/* 按钮组间距 */
.el-button-group .el-button {
  margin-right: 0;
}

.el-button + .el-button {
  margin-left: 8px;
}

/* 表单样式优化 */
.el-form-item {
  margin-bottom: 20px;
}

/* 对话框样式优化 */
.el-dialog__header {
  padding: 20px 20px 10px;
  border-bottom: 1px solid var(--el-border-color);
  margin-right: 0;
}

.el-dialog__body {
  padding: 20px;
}

.el-dialog__footer {
  padding: 10px 20px 20px;
  border-top: 1px solid var(--el-border-color);
}

/* 下拉菜单样式优化 */
.el-dropdown-menu {
  min-width: 120px;
}
</style>