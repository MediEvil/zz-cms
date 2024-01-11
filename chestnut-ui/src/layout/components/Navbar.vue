<template>
  <div class="navbar">
    <div class="project_title">CMS集群管理系统</div>

    <!-- <hamburger id="hamburger-container" :is-active="sidebar.openChangeSiteed" class="hamburger-container" /> -->

    <!-- <breadcrumb id="breadcrumb-container" class="breadcrumb-container" /> -->

    <top-nav id="topmenu-container" class="topmenu-container" />

    <div class="right-menu">
      <el-dropdown class="avatar-container right-menu-item hover-effect" trigger="click" style="margin-right: 8px">
        <div class="avatar-wrapper">
          <i class="el-icon-message"></i>
        </div>

        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item @click.native="setting = true">
            <span>公告</span>
          </el-dropdown-item>

          <el-dropdown-item divided @click.native="logout">
            <span>短消息</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>

    <div class="right-menu">
      <el-dropdown class="avatar-container right-menu-item hover-effect" trigger="click">
        <div class="avatar-wrapper">
          <i class="el-icon-user-solid"></i>
          <span class="user_name">{{ this.$store.getters.name }}</span>
          <i class="el-icon-caret-bottom" />
        </div>

        <el-dropdown-menu slot="dropdown">
          <router-link to="/user/profile">
            <el-dropdown-item>用户中心</el-dropdown-item>
          </router-link>

          <el-dropdown-item @click.native="handleClick('online')"> 在线用户 </el-dropdown-item>

          <router-link to="/user/profile">
            <el-dropdown-item>数据屏</el-dropdown-item>
          </router-link>

          <el-dropdown-item @click.native="handleClick('currentSite')"> 切换网站 </el-dropdown-item>

          <!-- <router-link to="/user/preference">
            <el-dropdown-item>{{ $t('Router.UserPreference') }}</el-dropdown-item>
          </router-link> -->

          <!-- <el-dropdown-item @click.native="setting = true">
            <span>{{ $t('Router.LayoutSetting') }}</span>
          </el-dropdown-item> -->

          <!-- <el-dropdown-item @click.native="setting = true">
            <span>{{ $t('Router.LayoutSetting') }}</span>
          </el-dropdown-item> -->

          <el-dropdown-item divided @click.native="logout">
            <span>{{ $t('Router.Logout') }}</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>

      <el-dialog title="切换网站" :visible.sync="openChangeSite" :modal-append-to-body="false" width="800px">
        <current-site
          id="current-site"
          ref="currentSite"
          :closeDialog.sync="openChangeSite"
          style="margin-top: -30px"
        />
      </el-dialog>

      <el-dialog title="在线用户" :visible.sync="openOnline" :modal-append-to-body="false" width="1000px">
        <online id="online" ref="online" :openType.sync="openType" style="margin-top: -50px" />
      </el-dialog>
    </div>
  </div>
</template>

<script>
  import { mapGetters } from 'vuex'
  import Breadcrumb from '@/components/Breadcrumb'
  import TopNav from '@/components/TopNav'
  import Hamburger from '@/components/Hamburger'
  import Screenfull from '@/components/Screenfull'
  import SizeSelect from '@/components/SizeSelect'
  import Search from '@/components/HeaderSearch'
  import ChestnutCMSGit from '@/components/ChestnutCMS/Git'
  import ChestnutCMSDoc from '@/components/ChestnutCMS/Doc'
  import LanguageSelect from '@/components/LanguageSelect'
  import CurrentSite from '@/components/CurrentSite'
  import PublishTask from '@/components/PublishTask'
  import online from '@/views/monitor/online'

  export default {
    components: {
      Breadcrumb,
      TopNav,
      Hamburger,
      Screenfull,
      SizeSelect,
      Search,
      ChestnutCMSGit,
      ChestnutCMSDoc,
      LanguageSelect,
      CurrentSite,
      PublishTask,
      online,
    },
    data() {
      return {
        openOnline: false,
        openChangeSite: false,
        user_name: undefined,
        openType: 'dialog',
      }
    },
    computed: {
      ...mapGetters(['sidebar', 'avatar', 'device']),
      setting: {
        get() {
          return this.$store.state.settings.showSettings
        },
        set(val) {
          this.$store.dispatch('settings/changeSetting', {
            key: 'showSettings',
            value: val,
          })
        },
      },
      topNav: {
        get() {
          return this.$store.state.settings.topNav
        },
      },
    },
    methods: {
      handleClick(name) {
        if (name == 'online') {
          this.openOnline = true
        }
        if (name == 'currentSite') {
          this.openChangeSite = true
          this.$nextTick(() => {
            this.$refs[name].initSite()
          })
        }
      },
      toggleClick() {
        this.$store.dispatch('app/toggleSideBar')
      },
      async logout() {
        this.$confirm(this.$t('Component.Layout.Navbar.ConfirmLogoutTip'), this.$t('Common.SystemTip'), {
          confirmButtonText: this.$t('Common.Yes'),
          cancelButtonText: this.$t('Common.No'),
          type: 'warning',
        })
          .then(() => {
            this.$store.dispatch('LogOut').then(() => {
              location.href = process.env.VUE_APP_PATH + 'index'
              // location.reload();
            })
          })
          .catch(() => {})
      },
    },
  }
</script>

<style lang="scss" scoped>
  .project_title {
    color: #303133;
    margin-left: 20px;
    font-weight: 700;
  }
  .navbar {
    width: 100%;
    height: 50px;
    overflow: hidden;
    position: fixed;
    background: #fff;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
    display: flex;
    top: 0;
    align-items: center;
    z-index: 1002;

    .hamburger-container {
      line-height: 46px;
      height: 100%;
      float: left;
      cursor: pointer;
      transition: background 0.3s;
      -webkit-tap-highlight-color: transparent;

      &:hover {
        background: rgba(0, 0, 0, 0.025);
      }
    }

    .breadcrumb-container {
      float: left;
    }

    .topmenu-container {
      flex: 1;
      display: flex;
      justify-content: right;
      margin-right: 4px;
    }

    .errLog-container {
      display: inline-block;
      vertical-align: top;
    }

    .right-menu {
      height: 100%;
      line-height: 50px;

      &:focus {
        outline: none;
      }

      .right-menu-item {
        display: inline-block;
        padding: 0 8px;
        height: 100%;
        font-size: 18px;
        color: #5a5e66;
        vertical-align: text-bottom;

        &.hover-effect {
          cursor: pointer;
          transition: background 0.3s;

          &:hover {
            background: rgba(0, 0, 0, 0.025);
          }
        }
      }

      .avatar-container {
        margin-right: 30px;

        .avatar-wrapper {
          .user_name {
            margin-left: 14px;
            font-size: 16px;
          }

          .user-avatar {
            cursor: pointer;
            width: 40px;
            height: 40px;
            border-radius: 10px;
          }

          .el-icon-caret-bottom {
            cursor: pointer;
            position: absolute;
            right: -15px;
            top: 25px;
            font-size: 12px;
          }
        }
      }
    }
  }
</style>
