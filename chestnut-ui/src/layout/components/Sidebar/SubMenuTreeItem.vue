<template>
    <div>
        <el-menu-item :style="menuSideStyle">

            <div class="menuBackColor center">
                <el-input class="input" placeholder="搜索" v-model="filterCatalogName" clearable size="mini"
                    suffix-icon="el-icon-search">
                </el-input>
            </div>

            <el-scrollbar :style="treeSideStyle" class="menuBackColor">
                <el-tree class="menu_tree" :data="treeData" :props="defaultProps" :expand-on-click-node="false"
                    node-key="id" ref="tree" :filter-node-method="filterNode" highlight-current
                    @node-click="clickDirectoryTree">
                </el-tree>
            </el-scrollbar>

            <div class="menuBackColor center" v-if="childType == 'R'">
                <el-input style="margin-top: -10px;" class="input" v-model="recent_views" clearable size="mini">
                </el-input>
            </div>

        </el-menu-item>
    </div>
</template>
  
<script>
import path from 'path'
import { isExternal } from '@/utils/validate'
import { getDirectoryTreeData } from "@/api/contentcore/resourceClass";
import { getCatalogTreeData } from "@/api/contentcore/catalog";
import AppLink from './Link'
export default {
    name: 'SubMenuTreeItem',
    components: { AppLink },
    props: {
        childType: {
            type: String,
            required: true
        },
        basePath: {
            type: String,
            default: ''
        }
    },
    data() {
        return {
            treeData: [],
            defaultProps: {
                children: "children",
                label: "label"
            },
            menuSideHeight: 800,
            treeSideHeight: 600,
            filterCatalogName: undefined,
            recent_views: '无'
        }
    },
    watch: {
        filterCatalogName(val) {
            this.$refs.tree.filter(val);
        },
    },
    created() {
        if (this.childType == 'R') {
            getDirectoryTreeData().then(response => {
                this.treeData = response.data.rows;
                this.menuSideHeight = (this.treeData.length * 40) + 100
                this.treeSideHeight = this.treeData.length * 40;
            });
        }

        if (this.childType == 'C') {
            getCatalogTreeData().then(response => {
                this.treeData = response.data.rows;
                this.menuSideHeight = this.treeData.length * 40 + 100
                this.treeSideHeight = this.treeData.length * 40;
            });
        }
    },
    computed: {
        treeSideStyle() {
            return {
                height: this.treeSideHeight + 'px',
                padding: 0,
            };
        },
        menuSideStyle() {
            return {
                height: this.menuSideHeight + 'px',
                padding: 0,
            };
        },

    },
    methods: {
        // 筛选节点
        filterNode(value, data) {
            if (!value) return true;
            return data.label.indexOf(value) > -1;
        },
        clickDirectoryTree(data) {
        },
        resolvePath(routePath, routeQuery) {
            if (isExternal(routePath)) {
                return routePath
            }
            if (isExternal(this.basePath)) {
                return this.basePath
            }
            if (routeQuery) {
                let query = JSON.parse(routeQuery);
                return { path: path.resolve(this.basePath, routePath), query: query }
            }
            return path.resolve(this.basePath, routePath)
        }
    }
}
</script>

<style lang="scss">
.menuBackColor {
    background-color: #304156 !important;
}

.center {
    text-align: center;
}

.input {
    width: 80% !important;

    input {
        background: #304156;
        color: #fff;
    }
}

.menu_tree {
    background-color: #304156 !important;

    .el-tree-node {
        color: rgb(191, 203, 217) !important;
        // padding-left: 20px !important;
        // line-height: 40px;
    }

    .el-tree-node__content {
        // padding-left: 10px !important;

    }
}

.el-scrollbar__wrap {
    overflow-x: hidden !important;
}
</style>


  