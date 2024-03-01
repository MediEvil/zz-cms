<template>
  <div
    :class="{ 'has-logo': showLogo }"
    :style="{
      backgroundColor: settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground,
    }"
  >
    <!-- <logo v-if="showLogo" :collapse="isCollapse" /> -->
    <el-scrollbar :class="settings.sideTheme" wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :default-openeds="activeSubMenu"
        :background-color="
          settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground
        "
        :text-color="settings.sideTheme === 'theme-dark' ? variables.menuColor : variables.menuLightColor"
        unique-opened
        :active-text-color="settings.theme"
        mode="vertical"
        ref="menu"
        @select="handleSelect"
      >
        <sidebar-item
          v-for="(route, index) in sidebarRouters"
          :key="route.path + index"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
  import { mapGetters, mapState } from 'vuex'
  import Logo from './Logo'
  import SidebarItem from './SidebarItem'
  import variables from '@/assets/styles/variables.scss'

  export default {
    components: { SidebarItem, Logo },
    mounted() {
      const route = this.$route
      let { path } = route

      // this.$refs.menu.openMenu('/information/information/management')
    },
    data() {
      return {
        activeMenu: '',
      }
    },
    watch: {
      $route: function (newVal, oldVal) {
        const { meta, path } = newVal

        //  如果第一个/到第二个/里的值mei变
        let newPath = newVal.path.split('/')[1]
        let oldPath = oldVal.path.split('/')[1]
        if (newPath == oldPath) {
          return
        }
        if (meta.activeMenu) {
          this.activeMenu = meta.activeMenu
        }
        this.activeMenu = path
      },
    },
    computed: {
      ...mapState(['settings']),
      ...mapGetters(['sidebarRouters', 'sidebar']),

      showLogo() {
        return this.$store.state.settings.sidebarLogo
      },
      variables() {
        return variables
      },
      activeSubMenu() {
        // const route = this.$route
        // let { path } = route
        // // console.log(typeof route.path)
        // // console.log(route.path.slice(0))
        // // console.log([route.path].slice(0))
        // // console gone wrong, but views is right
        // // if use [path], then console goes right, views gone wrong
        // return [path]
      },
    },
    methods: {
      handleSelect() {
        // console.log(this.$refs.menu.openedMenus)
      },
    },
  }
</script>
