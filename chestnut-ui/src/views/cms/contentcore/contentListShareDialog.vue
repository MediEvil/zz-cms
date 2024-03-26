<template>
  <el-dialog
    id="share-selector"
    :close-on-click-modal="false"
    :visible.sync="shareDialogVisible"
    append-to-body
    class="share-selector"
    style="padding: 10px 20px"
    title="信息呈送"
    width="1000px"
    @close="close"
  >
    <content-list-copy-selector :copy-type.sync="copyType" @site-change="handleChange" />

    <div class="tree-container tree-flex">
      <content-list-copy-catalog-tree
        :catalog-tree="catalogTree"
        :site-name="siteName"
        :tree-loading="treeLoading"
        @node-click="handleNodeClick"
      />

      <el-scrollbar style="height: 400px; width: 40%; margin-left: 20px; padding: 0 20px">
        <ul
          v-for="ct in copyTypeList"
          v-show="catalogIdList.find(item => item.copyType === ct.value).catalogs.length > 0"
        >
          <li class="type-title">{{ ct.label }}</li>
          <li
            v-for="(item, index) in catalogIdList.find(item => item.copyType === ct.value).catalogs"
            :key="item.id"
            class="selected-list"
          >
            {{ item.label }}
            <i class="el-icon-close" style="font-weight: bold" @click="deleteCatalog(ct.value, index, item.id)"></i>
          </li>
        </ul>
      </el-scrollbar>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handleOk">确定 </el-button>
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { submitShare } from '@/api/contentcore/content'
  import { getTreeData } from '@/api/contentcore/catalog'
  import contentListCopySelector from '@/views/cms/contentcore/contentListCopySelector'
  import contentListCopyCatalogTree from '@/views/cms/contentcore/contentListCopyCatalogTree'

  export default {
    name: 'contentListShareDialog',
    components: {
      contentListCopySelector,
      contentListCopyCatalogTree,
    },
    props: {
      selectedContents: {
        type: Array,
        default: [],
        required: true,
      },
      catalogId: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    data() {
      return {
        shareDialogVisible: false,
        treeLoading: false,
        // 栏目树数据
        catalogTree: [],
        // 站点名称
        siteName: '',
        copyType: 3,
        filterArray: [],
        selectedSiteId: this.$cache.local.get('CurrentSite'),
        catalogIdList: [
          { copyType: 4, catalogs: [] },
          { copyType: 3, catalogs: [] },
          { copyType: 1, catalogs: [] },
        ],
        copyTypeList: [
          { label: '链接呈送', value: 4 },
          { label: '引用呈送', value: 3 },
          { label: '实体呈送', value: 1 },
        ],
      }
    },
    methods: {
      open() {
        this.loadCatalogTreeData()
        this.shareDialogVisible = true
      },
      close() {
        this.filterArray = []
        this.catalogIdList = [
          { copyType: 4, catalogs: [] },
          { copyType: 3, catalogs: [] },
          { copyType: 1, catalogs: [] },
        ]
        this.shareDialogVisible = false
      },
      loadCatalogTreeData(siteId) {
        if (!siteId) {
          siteId = this.selectedSiteId
        }
        this.treeLoading = true
        getTreeData({
          siteId: siteId,
          catalogId: this.catalogId,
          // 呈送
          shareAndAcceptType: 1,
        }).then(response => {
          this.catalogTree = response.data.rows
          this.siteName = response.data.siteName
          this.treeLoading = false
        })
      },
      handleNodeClick(data) {
        this.filterArray.push({
          [this.selectedSiteId]: data.id,
        })

        let selectedCatalogs = this.catalogIdList.find(item => item.copyType === this.copyType).catalogs
        if (selectedCatalogs.length === 0) {
          selectedCatalogs.push(data)
        } else {
          let duplicated = selectedCatalogs.some(item => item.id === data.id)
          if (!duplicated) {
            selectedCatalogs.push(data)
          }
        }
        this.catalogIdList.find(item => item.copyType === this.copyType).catalogs = selectedCatalogs
      },
      deleteCatalog(type, index, itemId) {
        for (let i = 0; i < this.filterArray.length; i++) {
          if (Object.values(this.filterArray[i])[0] === itemId) {
            this.filterArray.splice(i, 1)
            break
          }
        }
        this.catalogIdList.find(item => item.copyType === type).catalogs.splice(index, 1)
      },
      handleChange(selected) {
        this.selectedSite = selected
        this.loadCatalogTreeData(selected)
      },
      handleOk() {
        let emptyCatalogIdList = true
        let arr = []
        // 选中的站点集合
        this.filterArray.map(item => {
          arr.push(Object.keys(item)[0])
        })
        let params = {}
        params.catalogIdList = []
        params.sourceCatalogId = this.catalogId
        params.contentIds = this.selectedContents.map(row => row.contentId)
        // 过滤选中的站点
        params.targetSiteIds = [...new Set(arr)]
        params.catalogIdList = this.catalogIdList.map(item => {
          let catalogIds = item.catalogs.map(catalog => catalog.id)
          if (catalogIds.length > 0) {
            emptyCatalogIdList = false
          }
          return { ...item, catalogIds }
        })

        if (emptyCatalogIdList) {
          this.$modal.msgError('请选择需要呈送的栏目')
        } else {
          submitShare(params).then(res => {
            this.$modal.msgSuccess(res.msg)
            this.$emit('ok')
            this.close()
          })
        }
      },
    },
  }
</script>

<style lang="scss" scoped>
  .tree-button {
    border: 0;
    background: 0;
    color: #606266;
  }

  .tree-button[disabled] {
    color: rgb(177, 171, 171) !important;
  }

  .share-flex {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    height: 30px;

    .share-label {
      width: 60px;
      color: #6a6a6a;
    }
  }

  .tree-flex {
    width: 100%;
    height: 100%;
    display: flex;
  }

  .type-title {
    background: #eee;
    font-weight: 700;
    color: #000;
    padding: 2px 0;
  }

  .selected-list {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-right: 20px;
    margin-bottom: 8px;
  }

  .share-selector .el-dialog__body {
    padding: 10px 20px;
  }

  .share-selector .header-toolbar {
    margin-bottom: 10px;
  }

  .share-selector .tree-container {
    margin: 10px 0;
  }

  .share-selector .tree-container .el-tree {
    height: 400px;
  }

  .share-selector .tree-container .el-scrollbar__wrap {
    overflow-x: hidden;
  }

  .share-selector .tree-container .tree-root {
    width: 100%;
    text-align: left;
  }

  .share-selector .tree-container .tree-root {
    width: 100%;
    text-align: left;
    border-radius: 0;
    padding: 5px;
  }

  .share-selector .tree-container .is-current {
    background-color: #edf6ff;
  }

  .share-selector .tree-container .tree-root:hover {
    background-color: #f5f7fa;
  }
</style>
