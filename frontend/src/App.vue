<template>
  <div id="app">
    <el-container>
      <el-header style="background: #409EFF; color: white; padding: 0 20px;">
        <h2 style="line-height: 60px; margin: 0;">课程选课排队系统</h2>
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f7fa;">
          <el-menu router mode="vertical" default-active="/courses" style="height: 100%;">
            <el-menu-item index="/courses">
              <i class="el-icon-menu"></i>
              <span slot="title">课程列表</span>
            </el-menu-item>
            <el-menu-item index="/selection">
              <i class="el-icon-user"></i>
              <span slot="title">学生选课</span>
            </el-menu-item>
            <el-menu-item index="/manage">
              <i class="el-icon-s-custom"></i>
              <span slot="title">教师管理</span>
            </el-menu-item>
            <el-menu-item index="/statistics">
              <i class="el-icon-data-line"></i>
              <span slot="title">统计信息</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff;">
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  height: 100vh;
}
</style>
