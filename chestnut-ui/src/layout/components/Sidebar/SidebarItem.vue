<template>
  <div v-if="!item.hidden">
    <template
      v-if="
        hasOneShowingChild(item.children, item) &&
        (!onlyOneChild.children || onlyOneChild.noShowingChildren) &&
        !item.alwaysShow
      "
    >
      <el-menu-item
        v-if="item.others.childType == 'M' || item.others == undefined"
        :index="resolvePath(onlyOneChild.path)"
        :class="{ 'submenu-title-noDropdown': !isNest }"
      >
        <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path, onlyOneChild.query)">
          {{ onlyOneChild.meta.title }}
        </app-link>
      </el-menu-item>

      <el-submenu
        v-if="item.others.childType == 'C' || item.others.childType == 'R'"
        :index="resolvePath(item.path)"
        popper-append-to-body
      >
        <template slot="title">
          <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path, onlyOneChild.query)">
            {{ onlyOneChild.meta.title }}
          </app-link>
        </template>
        <sub-menu-tree-item
          :childType="item.others.childType"
          :basePath="basePath"
          :resolved-path="resolvePath(item.path)"
        />
      </el-submenu>
    </template>

    <el-submenu v-else ref="subMenu" :index="resolvePath(item.path)" popper-append-to-body>
      <template slot="title">
        <item v-if="item.meta" :icon="item.meta && item.meta.icon" :title="item.meta.title" />
      </template>
      <sidebar-item
        v-for="child in item.children"
        :key="child.path"
        :is-nest="true"
        :item="child"
        :base-path="resolvePath(child.path)"
        class="nest-menu"
      />
    </el-submenu>
  </div>
</template>

<script>
  import path from 'path'
  import { isExternal } from '@/utils/validate'
  import Item from './Item'
  import AppLink from './Link'
  import FixiOSBug from './FixiOSBug'
  import SubMenuTreeItem from './SubMenuTreeItem.vue'

  export default {
    name: 'SidebarItem',
    components: { Item, AppLink, SubMenuTreeItem },
    mixins: [FixiOSBug],
    props: {
      // route object
      item: {
        type: Object,
        required: true,
      },
      isNest: {
        type: Boolean,
        default: false,
      },
      basePath: {
        type: String,
        default: '',
      },
    },
    data() {
      this.onlyOneChild = null
      return {}
    },
    methods: {
      hasOneShowingChild(children = [], parent) {
        if (!children) {
          children = []
        }
        const showingChildren = children.filter(item => {
          if (item.hidden) {
            return false
          } else {
            // Temp set(will be used if only has one showing child)
            this.onlyOneChild = item
            return true
          }
        })

        // When there is only one child router, the child router is displayed by default
        if (showingChildren.length === 1) {
          return true
        }

        // Show parent if there are no child router to display
        if (showingChildren.length === 0) {
          this.onlyOneChild = { ...parent, path: '', noShowingChildren: true }
          return true
        }

        return false
      },
      resolvePath(routePath, routeQuery) {
        if (isExternal(routePath)) {
          return routePath
        }
        if (isExternal(this.basePath)) {
          return this.basePath
        }
        if (routeQuery) {
          let query = JSON.parse(routeQuery)
          return { path: path.resolve(this.basePath, routePath), query: query }
        }

        return path.resolve(this.basePath, routePath)
      },
    },
  }
</script>
