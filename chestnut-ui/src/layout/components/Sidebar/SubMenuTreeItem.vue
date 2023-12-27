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
                    :default-expanded-keys="treeExpandedKeys" @node-click="clickDirectoryTree">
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
            recent_views: '无',
            treeExpandedKeys: []
        }
    },
    watch: {
        filterCatalogName(val) {
            this.$refs.tree.filter(val);
        },
    },
    created() {
        let ClientHegiht = document.documentElement.clientHeight
        let attrHeight = 56 * 3
        this.menuSideHeight = ClientHegiht - attrHeight - 100
        if (this.childType == 'R') {
            getDirectoryTreeData().then(response => {
                this.treeData = response.data.rows;
                this.treeSideHeight = this.menuSideHeight - 100;
                //默认选中
                // this.$nextTick(() => {
                //     this.selectedCatalogId = this.$cache.local.get("LastSelectedCatalogId");
                //     if (this.selectedCatalogId && this.$refs.tree) {
                //         this.$refs.tree.setCurrentKey(this.selectedCatalogId);
                //         this.treeExpandedKeys = [this.selectedCatalogId];
                //         this.$emit("node-click", this.$refs.tree.getCurrentNode());
                //     } else {
                //         let defaultCatalogId = this.catalogOptions[0].id
                //         this.$refs.tree.setCurrentKey(defaultCatalogId);
                //         this.treeExpandedKeys = [defaultCatalogId];
                //         this.$emit("node-click", this.$refs.tree.getCurrentNode());
                //     }
                // })
            });
        }

        if (this.childType == 'C') {
            getCatalogTreeData().then(response => {
                this.treeData = response.data.rows;
                this.treeSideHeight = this.menuSideHeight;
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
        // 兄弟传参
        clickDirectoryTree(data) {
            // 需要通过this.childType 区分传递的ID
            if (this.childType == 'C') {

                this.$router.push({ path: "/information/information/management" });
                this.$store.commit("SET_DATA", data.id);
            }
            if (this.childType == 'R') {
                // this.$router.push({ path: "/cms/ad/editor", query: { adSpaceId: this.adSpaceId, id: response.data } });
                // this.$store.commit("SET_DATA", data.id);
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
                let query = JSON.parse(routeQuery);
                return { path: path.resolve(this.basePath, routePath), query: query }
            }
            return path.resolve(this.basePath, routePath)
        },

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
}

.el-scrollbar__wrap {
    overflow-x: hidden !important;
}
</style>


  