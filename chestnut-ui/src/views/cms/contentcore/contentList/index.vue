<template>
  <div class="cms-content-list">
    <div>
      <content-list-search
        ref="contentListSearch"
        :query-params="queryParams"
        :search-ranges="dict.label.CMSContentSearchRange"
        :show-approve-status="showApproveStatus"
        :approve-status="dict.label.CMSContentApproveStatus"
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
              <el-dropdown-item @click.native="handleClickRecycle">回收站</el-dropdown-item>
              <el-dropdown-item @click.native="handleImport">导入 </el-dropdown-item>
              <el-dropdown-item @click.native="handleExport">导出 </el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleShare">呈送 </el-dropdown-item>
              <el-dropdown-item @click.native="handleAccept">获取 </el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleTransfer">转移</el-dropdown-item>
              <el-dropdown-item @click.native="handleSort">排序 </el-dropdown-item>
              <el-dropdown-item :disabled="multiple" @click.native="handleMerge">合并</el-dropdown-item>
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
      :row-show="handleRowShow"
      :row-download="handleRowDownlaod"
      :row-trace="handleRowTrace"
      :look-editor="handleLookEditor"
      :row-notpass="handleNotPassDialog"
      :catalogId="catalogId"
      :show-approve-status="showApproveStatus"
      :toClounm="toClounm"
    />

    <pagination
      v-show="total > 0"
      :limit.sync="queryParams.pageSize"
      :page.sync="queryParams.pageNum"
      :total="total"
      @pagination="loadContentList"
    />

    <!-- 置顶dialog -->
    <top-dialog ref="topDialog" @ok="loadContentList" />

    <!-- 录入人dialog -->
    <content-list-editor-info-dialog ref="editorInfoDialog" :catalog-id="catalogId" @close="loadContentList" />

    <!-- 导入dialog -->
    <content-list-import-dialog ref="importDialog" :catalog-id="catalogId" @close="loadContentList" />

    <!-- 导出dialog -->
    <content-list-export-dialog
      ref="exportDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      :query-params="queryParams"
      :title="queryParams.title"
      :showSearch="showSearch"
    />

    <!-- 呈送dialog -->
    <content-list-share-dialog
      ref="shareDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      @ok="loadContentList"
    />

    <!-- 接收dialog -->
    <content-list-accept-dialog
      ref="acceptDialog"
      :catalog-id="catalogId"
      :search-ranges="dict.type.CMSContentSearchRange"
      @ok="loadContentList"
    />

    <!-- 合并dialog -->
    <content-list-merge-dialog
      ref="mergeDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      @ok="handleMergeOk"
    />

    <!-- 转移dialog -->
    <content-list-transfer-dialog
      ref="transferDialog"
      :catalog-id="catalogId"
      :selected-contents="selectedRows"
      @ok="loadContentList"
    />

    <!-- 排序dialog -->
    <content-list-sort-dialog ref="sortDialog" :selected-contents="selectedRows" @ok="loadContentList" />

    <!-- 痕迹弹出框 -->
    <content-list-trace-dialog
      ref="traceDialog"
      :catalog-id="catalogId"
      @close="loadContentList"
      :selected-contents="selectedRows"
    />

    <!-- 删除信息-->
    <content-list-delete-dialog ref="contentDeleteDialog"></content-list-delete-dialog>
    <!-- 审核未通过弹窗-->
    <content-list-not-pass-dialog ref="contentNotPassDialog"></content-list-not-pass-dialog>

    <div class="preview-audio" v-if="previewShow">
      <div class="close-preview" @click="previewShow = false">
        <i class="el-icon-close"></i>
      </div>
      <div class="preview-mask"></div>
      <div class="preview-container">
        <el-image :src="imagePath" fit="cover"></el-image>
      </div>
    </div>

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
      <content-editor
        ref="editorDialog"
        :editorParams="editorParams"
        @close="editorDialogClose"
        @ok="editorDialogOk"
        @refresh="handleAdd"
        @handleShare="handleShare"
        v-if="editorDialogShow"
      />
    </el-dialog>
  </div>
</template>
<script>
  import {
    getContentList,
    delContent,
    publishContent,
    offlineContent,
    toSubmitApprove,
    submissionTrace,
    downLoad,
    batchApplyFor,
    getApproveByCatalogId,
  } from '@/api/contentcore/content'
  import contentTopDialog from './contentTopDialog'

  import contentEditor from '@/views/cms/contentcore/contentEditor'
  import contentListSearch from '@/views/cms/contentcore/contentListSearch'
  import contentListTable from '@/views/cms/contentcore/contentListTable'

  import contentListExportDialog from '@/views/cms/contentcore/contentListExportDialog'
  import contentListImportDialog from '@/views/cms/contentcore/contentListImportDialog'
  import contentListShareDialog from '@/views/cms/contentcore/contentListShareDialog'
  import contentListAcceptDialog from '@/views/cms/contentcore/contentListAcceptDialog'

  import contentListTraceDialog from '@/views/cms/contentcore/contentListTraceDialog'
  import contentListMergeDialog from '@/views/cms/contentcore/contentListMergeDialog'
  import contentListSortDialog from '@/views/cms/contentcore/contentListSortDialog'
  import contentListTransferDialog from '@/views/cms/contentcore/contentListTransferDialog'
  import contentListEditorInfoDialog from '@/views/cms/contentcore/contentListEditorInfoDialog'
  import { saveAs } from 'file-saver'
  import { blobValidate } from '@/utils/chestnut'
  import { listData } from '@/api/system/dict/data'
  import contentListDeleteDialog from './contentDeleteDialog'
  import contentListNotPassDialog from './contentNotPassDialog'

  export default {
    name: 'CMSContentList',
    components: {
      contentListSearch,
      'top-dialog': contentTopDialog,
      contentEditor,
      contentListTable,
      contentListExportDialog,
      contentListImportDialog,
      contentListTable,
      contentListShareDialog,
      contentListAcceptDialog,
      contentEditor,
      contentListTraceDialog,
      contentListSortDialog,
      contentListMergeDialog,
      contentListTransferDialog,
      contentListEditorInfoDialog,
      contentListDeleteDialog,
      contentListNotPassDialog,
    },
    dicts: ['CMSContentApproveStatus', 'CMSContentPublishStatus', 'CMSContentSearchRange'],
    props: {
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    computed: {
      // showApproveStatus() {
      //   return this.catalogNeedApprove()
      // },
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
          // '分类',
          '备注',
          '置顶',
          '图示',
          '序号',
          '审核',
          '审核人',
          '审核时间',
        ],
        checkBoxGroup: [
          '信息标题',
          '显示时间',
          '来源',
          '录入人',
          '发布',
          '预览',
          '痕迹',
          // '分类',
          '备注',
          '置顶',
          '图示',
          '序号',
        ],
        appendCheckBoxGroup: ['审核', '审核人', '审核时间'],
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
          { title: '审核', istrue: true },
          { title: '审核人', istrue: true },
          { title: '审核时间', istrue: true },
        ],
        previewShow: false,
        imagePath: undefined,
        showApproveStatus: false,
      }
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal
      },
      '$store.getters.catalog.id': {
        immediate: true,
        handler(newVal) {
          if (newVal && (newVal > 0 || newVal === '0')) {
            this.catalogId = newVal
            this.showApproveStatus = this.catalogNeedApprove()
            this.$nextTick(() => {
              this.$refs.contentListSearch.handleBack()
              this.showSearch = false
            })
            this.loadContentList()
          }
        },
      },
      showApproveStatus(newVal) {
        this.appendColunms()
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
      handleQuery() {
        this.queryParams.page = 1
        this.loadContentList()
      },
      // 新增
      handleAdd() {
        if (!this.catalogId) {
          this.$modal.msgError(this.$t('CMS.Content.SelectCatalogFirst'))
          return
        }
        this.openEditor(this.catalogId, 0, 'article', 0)
      },
      // 编辑
      handleEdit(row) {
        this.openEditor(row.catalogId, row.contentId, row.contentType, row.approveId, row.copyType, row.approveStatus)
      },
      // 置顶
      handleSetTop(row) {
        this.$refs.topDialog.open(row)
      },
      // 查看录入人
      handleLookEditor(row) {
        this.$refs.editorInfoDialog.open(row)
      },
      // 导入
      handleImport() {
        this.$refs.importDialog.open()
      },
      // 导出
      handleExport() {
        this.$refs.exportDialog.open()
      },
      // 呈送
      handleShare(arr) {
        if (arr.constructor === Array) {
          this.selectedRows = arr
        }
        this.$refs.shareDialog.open()
      },
      // 接收
      handleAccept() {
        this.$refs.acceptDialog.open()
      },
      // 排序
      handleSort() {
        this.$refs.sortDialog.open(this.catalogId)
      },
      // 合并
      handleMerge() {
        if (this.selectedRows.length < 2) {
          this.$message.error({
            message: '请选择多条信息',
          })
          return
        }
        this.$refs.mergeDialog.open()
      },
      // 选择信息合并后，打开新增页面
      handleMergeOk(contentHtml) {
        this.openEditor(this.catalogId, 0, 'article', 0, 0, contentHtml)
      },
      // 转移
      handleTransfer() {
        this.$refs.transferDialog.open()
      },
      // 点击图示
      handleRowShow(row) {
        this.previewShow = true
        this.imagePath = row.logoSrc
      },
      // 点击附件 下载
      handleRowDownlaod(row) {
        let params = {
          path: row.fileSrc,
        }
        downLoad(params).then(async data => {
          const isLogin = await blobValidate(data)
          if (isLogin) {
            saveAs(new Blob([data]), row.name)
          } else {
            const resText = await data.text()
            const rspObj = JSON.parse(resText)
            const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
            Message.error(errMsg)
          }
        })
      },
      // 点击痕迹
      handleRowTrace(row) {
        this.$refs.traceDialog.open(row.contentId)
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.loadContentList()
      },
      editorDialogOk() {
        this.editorDialogShow = false
        this.loadContentList()
      },
      handleRowShare(row) {
        // type 根据呈送还是获取 赋值
        let type = row.copyType == 0 ? 1 : 0
        submissionTrace({
          contentId: row.contentId,
          type: type,
        }).then(res => {
          this.submissionTraceHtmlContent = res.data
          this.shareDialogVisible = true
        })
      },
      openEditor(catalogId, contentId, contentType, approveId = 0, copyType = 0, approveStatus, contentHtml = null) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
          contentHtml,
          approveStatus,
        }
        this.$nextTick(() => {
          this.$refs.editorDialog.setInfoListBtn()
        })
      },
      handleDelete() {
        getApproveByCatalogId(this.selectedRows[0].catalogId).then(res => {
          let parmas = {
            contentIds: this.selectedRows.map(row => row.contentId),
            contentTitles: this.selectedRows.map(row => row.title),
            visible: res.data === 'Y' ? true : false,
            // 站点删除只保留回收站
            catalogId: this.catalogId,
          }
          this.$refs.contentDeleteDialog.show(parmas)
        })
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
      // 申请
      handleApprove() {
        batchApplyFor(this.selectedRows).then(response => {
          this.$modal.msgSuccess('批量申请成功')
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
        this.columnOpen = false
      },
      // 可见栏根据是否有审核补充选项
      appendColunms() {
        if (this.showApproveStatus || this.catalogId == 0) {
          this.checkBoxGroup = this.checkBoxGroup.concat(this.appendCheckBoxGroup)
          this.checkBoxGroup = [...new Set(this.checkBoxGroup)]
        } else {
          this.checkBoxGroup = this.checkBoxGroup.filter(item => !this.appendCheckBoxGroup.includes(item))
        }
      },
      // 点击回收站
      handleClickRecycle() {
        this.$parent.showRecycleList('recycle')
      },
      // 审核不通过弹窗
      handleNotPassDialog(row) {
        if (row.approveStatus === 2) {
          this.$refs.contentNotPassDialog.show(row)
        }
      },
      // 这里要判断这个栏目需不需要审核
      catalogNeedApprove() {
        if (this.catalogId > 0) {
          getApproveByCatalogId(this.catalogId).then(res => {
            this.showApproveStatus = res.data === 'Y' ? true : false
            return res.data === 'Y' ? true : false
          })
        } else {
          return false
        }
      },
      // 转到栏目
      toClounm(row) {
        this.$store.dispatch('dynamicMenu/setCatalog', { id: row.catalogId })
      },
    },
  }
</script>

<style lang="scss" scoped>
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

  .preview-audio {
    position: fixed;
    width: 100vw;
    height: 100vh;
    z-index: 100000;
    left: 0;
    top: 0;

    .preview-mask {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0, 0, 0, 0.8);
      z-index: 1;
    }

    .close-preview {
      position: relative;
      padding: 40px;
      font-size: 24px;
      color: #fff;
      text-align: right;
      z-index: 20;
    }

    .preview-container {
      position: relative;
      width: 100%;
      height: 100%;
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 2;
      top: -10%;
    }
  }
</style>
