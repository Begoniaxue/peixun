<template>
  <el-container style="height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '200px'" style="transition: width 0.3s">
      <div class="logo">
        <span v-show="!isCollapse">教务排课系统</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <template v-if="userStore.role === 'ADMIN'">
          <el-menu-item index="/admin/course">
            <el-icon><Reading /></el-icon>
            <template #title>课程管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/classroom">
            <el-icon><OfficeBuilding /></el-icon>
            <template #title>教室管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/class-group">
            <el-icon><UserFilled /></el-icon>
            <template #title>班级管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/student">
            <el-icon><User /></el-icon>
            <template #title>学员管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/teacher">
            <el-icon><Avatar /></el-icon>
            <template #title>教师管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/schedule">
            <el-icon><Calendar /></el-icon>
            <template #title>排课日历</template>
          </el-menu-item>
          <el-menu-item index="/admin/leave-approval">
            <el-icon><Document /></el-icon>
            <template #title>调课停课审批</template>
          </el-menu-item>
        </template>
        <template v-else>
          <el-menu-item index="/teacher/my-schedule">
            <el-icon><Calendar /></el-icon>
            <template #title>我的课表</template>
          </el-menu-item>
          <el-menu-item index="/teacher/attendance">
            <el-icon><Finished /></el-icon>
            <template #title>课堂签到</template>
          </el-menu-item>
          <el-menu-item index="/teacher/homework">
            <el-icon><EditPen /></el-icon>
            <template #title>布置作业</template>
          </el-menu-item>
          <el-menu-item index="/teacher/leave-request">
            <el-icon><Promotion /></el-icon>
            <template #title>请假</template>
          </el-menu-item>
          <el-menu-item index="/teacher/hour-consumption">
            <el-icon><Timer /></el-icon>
            <template #title>课时消耗录入</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <div class="header-right">
          <span class="username">{{ userStore.userInfo.realName || '用户' }}</span>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import {
  Reading, OfficeBuilding, UserFilled, User, Avatar,
  Calendar, Document, Finished, EditPen, Promotion,
  Timer, Fold, Expand
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const isCollapse = ref(false)

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #304156;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e6e6e6;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.username {
  font-size: 14px;
  color: #333;
}
.el-aside {
  background-color: #304156;
  overflow: hidden;
}
</style>
