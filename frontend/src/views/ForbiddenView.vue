<template>
  <div class="page-view forbidden-view">
    <el-result icon="warning" title="没有访问权限" sub-title="当前账号没有打开此页面所需的权限，请联系管理员调整角色授权。">
      <template #extra><el-button type="primary" @click="$router.replace('/dashboard')">返回工作台</el-button></template>
    </el-result>
  </div>
</template>
