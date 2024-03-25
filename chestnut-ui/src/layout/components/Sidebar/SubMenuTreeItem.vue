<template>
  <div>
    <el-menu-item :style="menuSideStyle" :index="index">
      <div class="center" v-if="childType == 'C'" :style="backgroundColor">
        <el-input
          :style="backgroundColor"
          placeholder="搜索"
          v-model="filterCatalogName"
          clearable
          size="mini"
          class="input"
          suffix-icon="el-icon-search"
        >
        </el-input>
      </div>
      <el-scrollbar :style="(menuSideStyle, treeSideStyle)">
        <el-tree
          :style="backgroundColor"
          :data="treeData"
          :props="defaultProps"
          :expand-on-click-node="false"
          node-key="id"
          ref="tree"
          :filter-node-method="filterNode"
          highlight-current
          :default-expand-all="true"
          :current-node-key="$store.getters.catalog.id"
          @node-click="handleNodeClick"
        >
        </el-tree>
      </el-scrollbar>

      <div class="center" v-if="childType == 'C'" :style="backgroundColor">
        <el-input
          style="margin-top: -10px"
          :style="backgroundColor"
          v-model="recent_views"
          clearable
          size="mini"
          class="input"
        >
        </el-input>
      </div>
    </el-menu-item>
  </div>
</template>

<script>
  import path from 'path'
  import { isExternal } from '@/utils/validate'
  import AppLink from './Link'
  import variables from '@/assets/styles/variables.scss'
  import { mapState } from 'vuex'

  export default {
    name: 'SubMenuTreeItem',
    components: { AppLink },
    props: {
      childType: {
        type: String,
        required: true,
      },
      basePath: {
        type: String,
        default: '',
      },
      treeData: {
        type: Array,
        required: true,
      },
      index: String,
    },
    data() {
      return {
        defaultProps: {
          children: 'children',
          label: 'label',
        },
        menuSideHeight: 0,
        treeSideHeight: 0,
        filterCatalogName: undefined,
        recent_views: '无',
        expandAll: false,
      }
    },
    watch: {
      filterCatalogName(val) {
        this.$refs.tree.filter(val)
      },
      '$store.getters.catalog.id'(val) {
        this.$refs['tree'].setCurrentKey(this.$store.getters.catalog.id)
      },
    },
    created() {
      let ClientHegiht = document.documentElement.clientHeight
      let attrHeight = 56 * 3
      this.menuSideHeight = ClientHegiht - attrHeight - 100
      this.treeSideHeight = this.menuSideHeight - 100
    },
    computed: {
      ...mapState(['settings']),

      treeSideStyle() {
        return {
          height: this.treeSideHeight + 'px',
          padding: 0,
        }
      },
      menuSideStyle() {
        return {
          height: this.menuSideHeight + 'px',
          padding: 0,
        }
      },
      variables() {
        return variables
      },
      defaultExpandedKeys() {
        let arr = []
        arr[0] = this.$store.getters.catalog.parentId
        return arr
      },
      backgroundColor() {
        return this.settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground
      },
    },
    methods: {
      // 筛选节点
      filterNode(value, data) {
        if (!value) return true
        return data.label.indexOf(value) > -1
      },
      // 节点点击事件
      handleNodeClick(data) {
        // 需要通过this.childType 区分传递的ID
        if (this.childType === 'C') {
          console.log(data)
          this.$store.dispatch('dynamicMenu/setCatalog', data)
        }
        if (this.childType === 'R') {
          this.expandAll = true
          this.$store.dispatch('dynamicMenu/setResource', data)
        }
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

<style lang="scss">
  .center {
    text-align: center;
  }

  .input {
    width: 80% !important;
  }

  .el-scrollbar__wrap {
    overflow-x: hidden !important;
  }
</style>
