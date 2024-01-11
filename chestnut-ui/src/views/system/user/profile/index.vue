<template>
  <div class="app-container">
    <el-tabs tab-position="left" style="height: 100%">
      <el-tab-pane label="个人资料">
        <el-col :span="18" :xs="24">
          <el-card>
            <div slot="header" class="clearfix">
              <span>个人资料</span>
            </div>
            <userInfo :userInfoData="userInfoData" />
          </el-card>
        </el-col>
      </el-tab-pane>

      <el-tab-pane label="修改密码">
        <el-col :span="18" :xs="24">
          <el-card>
            <div slot="header" class="clearfix">
              <span>修改密码</span>
            </div>
            <resetPwd />
          </el-card>
        </el-col>
      </el-tab-pane>
      <el-tab-pane label="个人菜单">
        <el-col :span="18" :xs="24">
          <el-card>
            <div slot="header" class="clearfix">
              <span>个人菜单</span>
            </div>
            <userMenu></userMenu>
          </el-card>
        </el-col>
      </el-tab-pane>

      <el-tab-pane label="个人待办">
        <el-col :span="18" :xs="24">
          <el-card>
            <div slot="header" class="clearfix">
              <span>个人待办</span>
            </div>
          </el-card>
        </el-col></el-tab-pane
      >

      <el-tab-pane label="个人设置">
        <el-col :span="18" :xs="24">
          <el-card>
            <div slot="header" class="clearfix">
              <span>个人设置</span>
            </div>
            <userSet :userSetData="userSetData"></userSet>
          </el-card>
        </el-col>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
  import userAvatar from './userAvatar'
  import userInfo from './userInfo'
  import resetPwd from './resetPwd'
  import userMenu from './userMenu.vue'
  import userSet from './userSet.vue'
  import { getUserProfile } from '@/api/system/user'

  export default {
    name: 'Profile',
    components: { userAvatar, userInfo, resetPwd, userMenu, userSet },
    data() {
      return {
        userInfoData: {},
        userSetData: {},
      }
    },
    created() {
      this.getUser()
    },
    methods: {
      getUser() {
        getUserProfile().then(response => {
          this.userInfoData = response.data
          this.userSetData = {
            copyTextAutoClearFlag: response.data.user.copyTextAutoClearFlag,
            firstImageFlag: response.data.user.firstImageFlag,
            imageWrapFlag: response.data.user.imageWrapFlag,
            sourceAutoFillFlag: response.data.user.sourceAutoFillFlag,
          }
        })
      },
    },
  }
</script>
