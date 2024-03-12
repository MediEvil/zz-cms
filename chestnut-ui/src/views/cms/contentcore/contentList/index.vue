<template>
  <div class="cms-content-list">
    <div>
      <content-list-search
        :query-params="queryParams"
        :search-ranges="dict.label.CMSContentSearchRange"
        :show-approve-status="showApproveStatus"
        :approve-status="dict.label.CMSContentApporveStatus"
        :publish-status="dict.label.CMSContentPublishStatus"
        :show-search="showSearch"
        show-publish-status
        @back="showSearch = !showSearch"
        @search="handleQuery"
      />
      <div></div>
      <div class="mb12" style="display: flex; justify-content: space-between; align-items: center">
        <div>
          <el-button v-if="catalogId > 0" plain size="mini" type="primary" @click="handleAdd">
            {{ $t('Common.Add') }}
          </el-button>

          <el-button :disabled="multiple" plain size="mini" type="primary" @click="handleDelete">删除 </el-button>

          <el-button v-if="catalogId > 0" :disabled="multiple" plain size="mini" type="primary" @click="handleApprove"
            >申请
          </el-button>

          <el-button :disabled="multiple" plain size="mini" type="primary" @click="handlePublish">
            {{ $t('CMS.ContentCore.Publish') }}
          </el-button>

          <el-button :disabled="multiple" class="mr10" plain size="mini" type="danger" @click="handleOffline">
            撤稿
          </el-button>

          <el-dropdown v-if="catalogId > 0" :disabled="multiple">
            <el-button class="mr10" plain size="mini" type="primary">
              分享<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>分享到微信</el-dropdown-item>
              <el-dropdown-item>分享到微博</el-dropdown-item>
              <el-dropdown-item>分享到微信及微博</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>

          <el-button v-if="catalogId > 0" class="mr10" plain size="mini" type="primary" @click="columnOpen = true"
            >可见栏</el-button
          >

          <el-dropdown v-if="catalogId > 0">
            <el-button plain size="mini" type="primary">
              更多<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>回收站</el-dropdown-item>
              <el-dropdown-item @click.native="handleImport">导入 </el-dropdown-item>
              <el-dropdown-item @click.native="handleExport">导出 </el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleShare">呈送 </el-dropdown-item>
              <el-dropdown-item @click.native="handleAccept">获取 </el-dropdown-item>
              <el-dropdown-item disabled>转移</el-dropdown-item>
              <el-dropdown-item disabled @click.native="handleSort">排序 </el-dropdown-item>
              <el-dropdown-item disabled>合并</el-dropdown-item>
              <el-dropdown-item disabled>批量修改</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>

        <div v-show="!showSearch">
          <el-input
            v-model="queryParams.title"
            class="mr10"
            clearable
            placeholder="请输入关键字"
            size="mini"
            style="width: 200px"
            @keyup.enter.native="handleQuery"
          />
          <el-button size="mini" type="primary" @click="handleQuery">检索 </el-button>
          <el-button class="ml10" size="mini" @click="showSearch = !showSearch"> 高级检索 </el-button>
        </div>
      </div>
    </div>

    <content-list-table
      ref="tableContentList"
      v-loading="loading"
      :data="contentList"
      :edit="handleEdit"
      :height="tableHeight"
      :max-height="tableMaxHeight"
      :preview="handlePreview"
      :row-share="handleRowShare"
      :selection-change="handleSelectionChange"
      :set-top="handleSetTop"
      :colData="colData"
    />

    <pagination
      v-show="total > 0"
      :limit.sync="queryParams.pageSize"
      :page.sync="queryParams.pageNum"
      :total="total"
      @pagination="loadContentList"
    />

    <!--    todo:置顶也要改-->
    <top-dialog ref="topDialog" />

    <!-- 导入对话框 -->
    <content-list-import-dialog ref="importDialog" :catalog-id="catalogId" @close="loadContentList" />

    <!-- 导出对话框 -->
    <content-list-export-dialog
      ref="exportDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      :query-params="queryParams"
      :title="queryParams.title"
      :showSearch="showSearch"
    />

    <content-list-share-dialog
      ref="shareDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      @ok="loadContentList"
    />

    <content-list-accept-dialog
      ref="acceptDialog"
      :catalog-id="catalogId"
      :search-ranges="dict.type.CMSContentSearchRange"
      @ok="loadContentList"
    />

    <!-- 行内点击呈送查看呈送痕迹   -->
    <el-dialog :visible.sync="shareDialogVisible" append-to-body title="信息呈送查看" width="400px">
      <span v-html="submissionTraceHtmlContent"></span>
    </el-dialog>

    <!-- 可见栏-->
    <el-dialog title="可见栏" :visible.sync="columnOpen" width="600px" append-to-body style="margin-top: 18vh">
      <div style="margin-top: -20px">
        <b style="color: #000; font-size: 15px">请设置可以在列表中展示的栏:</b>
        <el-checkbox-group v-model="checkedColumns" size="mini" style="width: 100%; margin-top: 18px" text-color="#000">
          <template v-for="item in checkBoxGroup">
            <el-checkbox
              :label="item"
              :value="item"
              :disabled="item == '信息标题'"
              style="width: 80px; margin-bottom: 12px"
            ></el-checkbox>
          </template>
        </el-checkbox-group>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="setColunms" size="small" type="primary">确定</el-button>
        <el-button @click="columnOpen = false" size="small">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 内容编辑 -->
    <el-dialog :show-close="false" :visible="editorDialogShow" class="editor-dialog" :modal="false" fullscreen>
      <content-editor :editorParams="editorParams" @close="editorDialogClose" @ok="editorDialogOk" />
    </el-dialog>

    <!-- 内容排序组件 todo:这个要重做 -->
    <cms-content-sort
      :cid="catalogId"
      :open="openContentSortDialog"
      @close="handleContentSortDialogClose"
      @ok="handleContentSortDialogOk"
    ></cms-content-sort>
  </div>
</template>
<script>
  import {
    getContentList,
    delContent,
    publishContent,
    sortContent,
    offlineContent,
    toSubmitApprove,
    submissionTrace,
  } from '@/api/contentcore/content'
  import CMSContentSort from '@/views/cms/contentcore/contentSortDialog'
  import contentEditor from '@/views/cms/contentcore/contentEditor'

  import contentListSearch from '@/views/cms/contentcore/contentListSearch'
  import contentListTable from '@/views/cms/contentcore/contentListTable'

  import contentTopDialog from './contentTopDialog'
  import contentListExportDialog from '@/views/cms/contentcore/contentListExportDialog'
  import contentListImportDialog from '@/views/cms/contentcore/contentListImportDialog'
  import contentListShareDialog from '@/views/cms/contentcore/contentListShareDialog'
  import contentListAcceptDialog from '@/views/cms/contentcore/contentListAcceptDialog'

  import { listData } from '@/api/system/dict/data'

  export default {
    name: 'CMSContentList',
    components: {
      'cms-content-sort': CMSContentSort,
      contentListSearch,
      'top-dialog': contentTopDialog,
      contentListExportDialog,
      contentListImportDialog,
      contentListTable,
      contentListShareDialog,
      contentListAcceptDialog,
      contentEditor,
    },
    dicts: ['CMSContentApporveStatus', 'CMSContentPublishStatus', 'CMSContentSearchRange'],
    props: {
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    computed: {
      showApproveStatus() {
        return this.catalogNeedApprove
      },
      catalogNeedApprove() {
        //todo: 这里要判断这个栏目需不需要审核
        return true
      },
    },
    data() {
      return {
        // 遮罩层
        loading: false,
        showSearch: false,
        catalogId: this.$store.getters.catalog.id,
        contentList: null,
        total: 0,
        tableHeight: 600, // 表格高度
        tableMaxHeight: 600, // 表格最大高度
        selectedRows: [], // 表格选中行
        multiple: true,
        //todo: 搜索要重做
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          title: undefined,
          contentType: undefined,
          fieldOfSearch: undefined,
          status: undefined,
          approveStatus: undefined,
          catalogId: undefined,
          beginTime: undefined,
          endTime: undefined,
        },
        openContentSortDialog: false, // 内容选择弹窗
        editorDialogShow: false,
        editorParams: {},
        shareDialogVisible: false,
        submissionTraceHtmlContent: undefined,
        columnOpen: false, //可见栏目选择组件
        // 当前选中的多选框，代表当前展示的列
        checkedColumns: [
          '信息标题',
          '显示时间',
          '来源',
          '录入人',
          '发布',
          '预览',
          '痕迹',
          '分类',
          '备注',
          '置顶',
          '图示',
          '序号',
        ],
        checkBoxGroup: [
          '信息标题',
          '显示时间',
          '来源',
          '录入人',
          '发布',
          '预览',
          '痕迹',
          '分类',
          '备注',
          '置顶',
          '图示',
          '序号',
        ],
        colData: [
          { title: '信息标题', istrue: true },
          { title: '显示时间', istrue: true },
          { title: '来源', istrue: true },
          { title: '录入人', istrue: true },
          { title: '发布', istrue: true },
          { title: '预览', istrue: true },
          { title: '痕迹', istrue: true },
          { title: '分类', istrue: true },
          { title: '备注', istrue: true },
          { title: '置顶', istrue: true },
          { title: '图示', istrue: true },
          { title: '序号', istrue: true },
        ],
      }
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal
      },
      '$store.getters.catalog.id'(newVal) {
        if (newVal && (newVal > 0 || newVal === '0')) {
          this.catalogId = newVal
          this.loadContentList()
        }
      },
    },
    created() {
      this.changeTableHeight()
      this.loadContentList()
      if (JSON.parse(localStorage.getItem('setColumn'))) {
        this.checkedColumns = JSON.parse(localStorage.getItem('setColumn'))
      }
      this.setColunms()
    },
    methods: {
      loadContentList() {
        this.loading = true
        this.queryParams.catalogId = this.catalogId
        getContentList(this.queryParams).then(response => {
          this.contentList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleSelectionChange(selection) {
        this.selectedRows = selection
        this.multiple = !selection.length
      },
      // todo: 等排序写完这个方法应该不用了，可以删除
      toggleAllCheckedRows() {
        this.selectedRows.forEach(row => {
          this.$refs.tableContentList.toggleRowSelection(row, false)
        })
        this.selectedRows = []
      },
      handleQuery() {
        this.queryParams.page = 1
        this.loadContentList()
      },
      handleAdd() {
        if (!this.catalogId) {
          this.$modal.msgError(this.$t('CMS.Content.SelectCatalogFirst'))
          return
        }
        this.openEditor(this.catalogId, 0, 'article', 0)
      },
      handleEdit(row) {
        this.openEditor(row.catalogId, row.contentId, row.contentType, row.approveId, row.copyType)
      },
      handleImport() {
        this.$refs.importDialog.open()
      },
      handleExport() {
        this.$refs.exportDialog.open()
      },
      handleShare() {
        this.$refs.shareDialog.open()
      },
      handleAccept() {
        this.$refs.acceptDialog.open()
      },
      editorDialogClose() {
        this.editorDialogShow = false
      },
      editorDialogOk() {
        this.editorDialogShow = false
        this.loadContentList()
      },
      handleRowShare(row) {
        let type = row.copyType == 0 ? 1 : 0
        submissionTrace({
          contentId: row.contentId,
          type: type,
        }).then(res => {
          this.submissionTraceHtmlContent = res.data
          this.shareDialogVisible = true
        })
      },
      openEditor(catalogId, contentId, contentType, approveId = 0, copyType = 0) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
        }
      },
      handleDelete(row) {
        let parmas = {
          contentIds: row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId),
          ope: 0,
        }
        this.$modal
          .confirm(this.$t('Common.ConfirmDelete'))
          .then(function () {
            return delContent(parmas)
          })
          .then(() => {
            this.$modal.msgSuccess(this.$t('Common.DeleteSuccess'))
            this.loadContentList()
          })
          .catch(function () {})
      },
      handlePublish(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(row => row.contentId)
        let data = {
          contentIds,
          approveId: this.selectedRows[0].approveId,
        }
        let that = this
        this.$modal.confirm(`您确定要发布这${contentIds.length}条记录吗`).then(function () {
          publishContent(data).then(response => {
            that.$modal.msgSuccess(that.$t('CMS.ContentCore.PublishSuccess'))
            that.loadContentList()
          })
        })
      },
      handleOffline(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId)
        let that = this
        this.$modal.confirm(`您确定要撤稿这${contentIds.length}条记录吗`).then(function () {
          offlineContent(contentIds).then(response => {
            that.$modal.msgSuccess(that.$t('Common.OpSuccess'))
            that.loadContentList()
          })
        })
      },
      handlePreview(row) {
        let contentId = undefined
        if (row) {
          contentId = row.contentId
        } else if (this.selectedRows.length > 0) {
          contentId = this.selectedRows[0].contentId
        } else {
          this.$modal.msgWarning(this.$t('CMS.Content.SelectRowFirst'))
          return
        }
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
      },
      changeTableHeight() {
        let height = document.body.offsetHeight // 网页可视区域高度
        this.tableHeight = height - 200
        this.tableMaxHeight = this.tableHeight
      },
      handleSetTop(row) {
        this.$refs.topDialog.open(row)
      },
      handleSort(row) {
        if (row.contentId) {
          this.toggleAllCheckedRows()
          this.selectedRows.push(row)
        }
        this.openContentSortDialog = true
      },
      handleContentSortDialogOk(contents) {
        if (contents && contents.length > 0) {
          this.doSort(contents[0].contentId)
        }
      },
      handleContentSortDialogClose() {
        this.openContentSortDialog = false
      },
      doSort(targetContentId) {
        const data = {
          contentId: this.selectedRows[0].contentId,
          targetContentId: targetContentId,
        }
        sortContent(data).then(response => {
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
          this.openContentSortDialog = false
          this.loadContentList()
        })
      },
      // todo:审核也要重做
      handleApprove(row) {
        const contentIds = row.contentId ? [row.contentId] : this.selectedRows.map(item => item.contentId)
        const approveIds = row.approveId ? [row.approveId] : this.selectedRows.map(item => item.approveId)
        let data = []
        if (contentIds.length > 0) {
          for (let i = 0; i < contentIds.length; i++) {
            data.push({
              contentId: contentIds[i],
              approveId: approveIds[i],
            })
          }
        } else {
          data = [
            {
              contentId: contentIds,
              approveId: approveIds,
            },
          ]
        }
        toSubmitApprove(data).then(response => {
          this.$modal.msgSuccess('提交审批成功')
          this.loadContentList()
        })
      },
      // 可见栏
      setColunms() {
        localStorage.setItem('setColumn', JSON.stringify(this.checkedColumns))
        let arr = this.checkBoxGroup.filter(i => !this.checkedColumns.includes(i))
        this.colData.filter(i => {
          if (arr.indexOf(i.title) != -1) {
            i.istrue = false
          } else {
            i.istrue = true
          }
        })
        // this.reload = Math.random()
        this.columnOpen = false
      },
    },
  }
</script>

<style lang="scss" scoped>
  // todo: contentList相关的样式都要排查
  .cite {
    color: #fff;
    background: red;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }

  .link {
    color: #fff;
    background: #1890ff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }

  .article {
    color: #000;
    background: #fff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
    font-size: 20px;
  }

  .down-flex {
    display: flex;
    flex-wrap: wrap;

    p {
      margin-right: 20px;
      color: blue;
      text-decoration: underline;
      cursor: pointer;
    }
  }

  .mr10 {
    margin-right: 10px;
  }

  .cms-content-list .head-container .el-select .el-input {
    width: 110px;
  }

  .cms-content-list .el-divider {
    margin-top: 10px;
  }

  .cms-content-list .el-tabs__header {
    margin-bottom: 10px;
  }

  .cms-content-list .pagination-container {
    height: 30px;
  }

  .cms-content-list .row-more-btn {
    padding-left: 10px;
  }

  .cms-content-list .top-icon {
    font-weight: bold;
    font-size: 12px;
    color: green;
  }

  .cms-content-list .content_attr {
    margin-left: 2px;
  }

  .editor-dialog {
    z-index: 1002 !important;

    ::v-deep .el-dialog__header {
      display: none;
    }
  }
</style>
