<template>
  <el-dialog :visible.sync="dialogVisible" @close="handleClose" width="800px" title="选择栏目">
    <el-row style="height: 400px">
      <el-col :span="11">
        <el-select v-model="selectedSiteId" placeholder="请选择" style="width: 100%" @change="handleChange">
          <el-option v-for="site in siteList" :key="site.siteId" :label="site.name" :value="site.siteId"> </el-option>
        </el-select>

        <el-input v-model="catalogId" placeholder="请输入ID" style="margin: 4px 0">
          <template slot="prepend">栏目ID</template>
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        <div>
          <i class="el-icon-s-home" style="font-weight: bold; margin: 8px"> {{ siteName }} </i>
        </div>
        <el-scrollbar style="height: 290px; width: 90%">
          <el-tree
            ref="tree"
            v-loading="catalogTreeLoading"
            :data="catalogTree"
            :filter-node-method="filterNode"
            :props="defaultProps"
            check-strictly
            node-key="id"
            show-checkbox
            @check="handleCheck"
          >
            <span slot-scope="{ node, data }" class="custom-tree-node">
              <span>{{ node.label }}</span>
            </span>
          </el-tree>
        </el-scrollbar>
      </el-col>

      <el-col :span="12" style="border: 1px solid #ddd; height: 100%; padding: 10px 12px; margin-left: 20px">
        <el-scrollbar style="height: 100%; width: 100%">
          <ul>
            <li v-for="(catalog, index) in selectedCatalog" :key="catalog.id">
              {{ catalog.nameWithSite }}
              <i class="el-icon-close" style="font-weight: bold" @click="handleRemove(index)"></i>
            </li>
          </ul>
        </el-scrollbar>
      </el-col>
    </el-row>

    <span slot="footer" class="dialog-footer">
      <el-button @click="dialogVisible = false">关闭</el-button>
    </span>
  </el-dialog>
</template>

<script>
  import { getTreeData } from '@/api/contentcore/catalog'

  export default {
    name: 'catalogInfoSyncSelectDialog',

    props: {
      siteList: {
        type: Array,
        default: [],
        require: true,
      },
      handleClose: {
        type: Function,
        default: () => {},
      },
    },

    data() {
      return {
        dialogVisible: false,
        type: '',
        selectedSiteId: this.siteList[0].siteId,
        siteName: undefined,
        catalogTreeLoading: false,
        catalogTree: [],
        catalogId: undefined,
        occupiedKeys: [],
        selectedCatalog: [],
        shareAndAcceptType: 0,
        defaultProps: {
          label: 'label',
          children: 'children',
          disabled: data => {
            if (this.occupiedKeys.some(catalogId => catalogId === data.catalogId)) {
              return true
            }
            return data.disabled
          },
        },
        currentCid: undefined,
      }
    },
    mounted() {
      // this.loadCatalogTreeData(this.siteList[0].siteId)
    },

    methods: {
      openDialog(type, { checkedCatalogList, occupiedCatalogIdList, currentCid }) {
        this.currentCid = currentCid
        this.dialogVisible = true
        this.occupiedKeys = occupiedCatalogIdList
        this.selectedCatalog = checkedCatalogList
        this.type = type
        if (type == 'getReferencesList' || type == 'getLinkList') {
          this.shareAndAcceptType = 0
        } else {
          this.shareAndAcceptType = 1
        }
        this.$nextTick(() => {
          this.loadCatalogTreeData(this.selectedSiteId)
        })
      },

      loadCatalogTreeData(siteId) {
        this.catalogTreeLoading = true
        getTreeData({
          siteId: siteId,
          shareAndAcceptType: this.shareAndAcceptType,
          catalogId: this.currentCid,
        }).then(res => {
          this.catalogTree = res.data.rows
          this.siteName = res.data.siteName
          let checkedKeys = this.selectedCatalog.map(catalog => catalog.catalogId)
          this.$refs.tree.setCheckedKeys([...checkedKeys, ...this.occupiedKeys], true)
          this.catalogTreeLoading = false
        })
      },

      handleChange(selectedSiteId) {
        this.loadCatalogTreeData(selectedSiteId)
      },

      handleSearch() {
        this.$refs.tree.filter(this.catalogId)
      },

      filterNode(value, data) {
        if (!value) {
          return true
        }
        return data.id === value
      },

      handleCheck(data, { checkedNodes }) {
        let checked = checkedNodes.some(catalog => {
          if (catalog.catalogId === data.catalogId) {
            return true
          }
        })
        if (checked) {
          this.selectedCatalog.push({
            ...data,
            nameWithSite: this.siteName + '/' + data.label,
          })
        } else {
          this.selectedCatalog.map((catalog, index) => {
            if (catalog.catalogId == data.catalogId) {
              this.selectedCatalog.splice(index, 1)
            }
          })
        }
      },
      handleRemove(index) {
        this.$refs.tree.setChecked(this.selectedCatalog[index].catalogId, false)
        this.selectedCatalog.splice(index, 1)
      },
    },
  }
</script>

<style scoped></style>
