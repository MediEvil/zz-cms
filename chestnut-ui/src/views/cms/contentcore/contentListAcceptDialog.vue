<template>
  <el-dialog
    id="share-selector"
    :close-on-click-modal="false"
    :visible.sync="acceptDialogVisible"
    append-to-body
    class="share-selector"
    style="padding: 10px 20px"
    title="信息获取"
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
      <el-scrollbar style="height: 400px; width: 70%; margin-left: 20px">
        <div>
          <content-list-search
            :query-params="queryParams"
            :show-search="showSearch"
            @back="showSearch = !showSearch"
            @search="handleQuery"
            :search-ranges="dict.label.CMSContentSearchRange"
          />

          <el-button
            :disabled="!multiple"
            class="mb12"
            icon="el-icon-check"
            size="mini"
            type="primary"
            @click="handleSubmit"
            >选择
          </el-button>
          <el-button icon="el-icon-search" size="mini" type="primary" @click="handleQuery">检索 </el-button>

          <div v-show="!showSearch" class="mb12">
            <el-input
              v-model="queryParams.title"
              class="mr10"
              clearable
              placeholder="请输入关键字"
              size="mini"
              style="width: 200px"
              @keyup.enter.native="handleQuery"
            />
            <el-button size="mini" @click="showSearch = !showSearch">高级检索 </el-button>
          </div>

          <el-table
            ref="shareContentList"
            v-loading="loading"
            :data="contentList"
            :height="tableHeight"
            :max-height="tableMaxHeight"
            size="small"
            @selection-change="handleSelectionChange"
          >
            <el-table-column align="center" type="selection" width="50" />
            <el-table-column align="center" width="40">
              <template slot-scope="scope">
                <div v-if="scope.row.copyType === 3" class="cite">引</div>
                <div v-else-if="scope.row.copyType === 4" class="link">链</div>
                <i v-else class="el-icon-document article"></i>
              </template>
            </el-table-column>
            <el-table-column label="信息标题" prop="title" show-overflow-tooltip />
            <el-table-column align="center" label="显示时间" prop="displayTime" width="160">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.publishDate) }}</span>
              </template>
            </el-table-column>
            <el-table-column align="center" label="发布" prop="status" width="80">
              <template slot-scope="scope">
                <div v-for="item in dict.type.CMSContentPublishStatus" :key="item.label">
                  <el-tag v-if="scope.row.status == item.value" :type="item.type">
                    {{ item.label }}
                  </el-tag>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <pagination
            v-show="total > 0"
            :limit.sync="queryParams.pageSize"
            :page.sync="queryParams.pageNum"
            :total="total"
            @pagination="loadContentList"
          />
        </div>
      </el-scrollbar>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleCancel">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { pullListData, submitAccept } from '@/api/contentcore/content'
  import { getTreeData } from '@/api/contentcore/catalog'
  import contentListCopySelector from '@/views/cms/contentcore/contentListCopySelector'
  import contentListCopyCatalogTree from '@/views/cms/contentcore/contentListCopyCatalogTree'
  import contentListSearch from '@/views/cms/contentcore/contentListSearch'

  export default {
    name: 'contentListAcceptDialog',
    components: {
      contentListCopySelector,
      contentListCopyCatalogTree,
      contentListSearch,
    },
    dicts: ['CMSContentSearchRange', 'CMSContentPublishStatus'],
    props: {
      catalogId: {
        type: String,
        default: undefined,
        required: false,
      },
      searchRange: {
        type: Array,
      },
    },
    data() {
      return {
        acceptDialogVisible: false,
        treeLoading: false,
        // 栏目树数据
        catalogTree: [],
        copyType: 3,
        // 站点名称
        siteName: '',
        selectedSiteId: this.$cache.local.get('CurrentSite'),
        showSearch: false,
        loading: false,
        contentList: null,
        total: 0,
        tableHeight: 400, // 表格高度
        tableMaxHeight: 400, // 表格最大高度
        selectedRows: [], // 表格选中行
        multiple: true,
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          title: undefined,
          fieldOfSearch: undefined,
          catalogId: undefined,
          beginTime: undefined,
          endTime: undefined,
          siteId: this.$cache.local.get('CurrentSite'),
        },
      }
    },
    methods: {
      open() {
        this.loadCatalogTreeData()
        this.acceptDialogVisible = true
      },
      close() {
        this.queryParams = {
          pageNum: 1,
          pageSize: 10,
          title: undefined,
          fieldOfSearch: undefined,
          catalogId: undefined,
          beginTime: undefined,
          endTime: undefined,
          siteId: this.$cache.local.get('CurrentSite'),
        }
        this.contentList = null
        this.acceptDialogVisible = false
      },
      loadContentList() {
        this.loading = true
        pullListData(this.queryParams).then(response => {
          this.contentList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleSelectionChange(selection) {
        this.selectedRows = selection
        this.multiple = !selection.length
      },
      handleQuery() {
        this.queryParams.page = 1
        this.loadContentList()
      },
      handleSubmit() {
        let contentIds = this.selectedRows.map(row => row.contentId)
        let params = {}
        // 最左侧的树状图ID
        params.catalogIdList = [
          {
            copyType: this.copyType,
            catalogIds: [this.catalogId],
          },
        ]
        // 选中树状图栏目的ID
        params.sourceCatalogId = this.queryParams.catalogId
        // 子组件选中的文章内容ID数组
        params.contentIds = contentIds
        // 选中的目标站点
        params.targetSiteIds = [this.selectedSiteId]
        submitAccept(params).then(res => {
          this.$modal.msgSuccess(res.msg)
          this.close()
          this.$emit('ok')
        })
      },
      reset() {
        this.contentList = []
        this.showSearch = false
        this.total = 0
        this.selectedRows = []
        this.queryParams.pageNum = 1
      },
      loadCatalogTreeData(siteId) {
        if (!siteId) {
          siteId = this.selectedSiteId
        }
        this.treeLoading = true
        getTreeData({
          siteId: siteId,
          catalogId: this.catalogId,
          // 获取
          shareAndAcceptType: 0,
        }).then(response => {
          this.catalogTree = response.data.rows
          this.siteName = response.data.siteName
          this.treeLoading = false
        })
      },
      handleNodeClick(data) {
        this.queryParams.catalogId = data.catalogId
        this.loadContentList()
      },
      handleChange(selected) {
        this.selectedSite = selected
        this.loadCatalogTreeData(selected)
        this.queryParams.siteId = selected
      },
      handleCancel() {
        this.reset()
        this.close()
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
