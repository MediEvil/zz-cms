<template>
  <div class="app-container">
    <content-list-search
      :query-params="queryParams"
      :search-ranges="dict.label.CMSContentSearchRange"
      :show-approve-status="showApproveStatus"
      :approve-status="dict.label.CMSContentApproveStatus"
      :publish-status="dict.label.CMSContentPublishStatus"
      :show-search="moreQueryVisible"
      show-publish-status
      @back="moreQueryVisible = !moreQueryVisible"
      @search="handleQuery"
    />
    <el-row :gutter="24" v-show="!moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini" class="el-form-search mb12">
        <el-form-item prop="title">
          <el-input v-model="queryParams.title" placeholder="请输入关键字"> </el-input>
        </el-form-item>
        <el-form-item>
          <el-button-group>
            <el-button type="primary" @click="handleQuery">检索</el-button>
            <el-button type="default" @click="moreQueryVisible = true">高级检索</el-button>
          </el-button-group>
        </el-form-item>
      </el-form>
    </el-row>

    <el-table v-loading="loading" :data="contentList">
      <el-table-column type="selection" width="60" align="center"></el-table-column>
      <el-table-column align="center" width="40" prop="catalogName">
        <template slot-scope="scope">
          <show-icon-by-copy-type :copyType="scope.row.copyType" />
        </template>
      </el-table-column>
      <el-table-column label="信息标题" align="center" prop="title">
        <template slot-scope="scope">
          <el-link @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}
          </el-link>
        </template>
      </el-table-column>
      <el-table-column label="所属栏目" width="120" align="center" prop="catalogName" />
      <el-table-column label="显示时间" width="180" align="center" prop="displayTime" />
      <el-table-column label="录入人" width="120" align="center" prop="editor" />
      <el-table-column label="审核" align="center" width="180" prop="approveStatus">
        <template slot-scope="scope">
          <span @click="openNotPassPage(scope.row)" v-if="scope.row.approveStatus == 0">
            <dict-tag :options="dict.type.CMSContentApproveStatus" :value="scope.row.approveStatus" />
          </span>
          <span @click="openNotPassPage(scope.row)" v-else>
            <dict-tag
              :options="dict.type.CMSContentApproveStatus"
              :value="scope.row.approveStatus ? scope.row.approveStatus : 3"
            />
          </span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" width="120" align="center" prop="approveBy" />
      <el-table-column label="审核时间" align="center" width="180" prop="approveTime" />
      <el-table-column label="发布" align="center" width="80" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.CMSContentPublishStatus" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="预览" align="center" width="60" prop="preview">
        <template slot-scope="scope">
          <img
            src="@/assets/images/preview.png"
            style="width: 16px; cursor: pointer"
            class="behind-img"
            @click="handlePreview(scope.row.contentId)"
          />
        </template>
      </el-table-column>
      <el-table-column label="痕迹" align="center" width="60" prop="catalogName">
        <template slot-scope="scope">
          <i class="el-icon-printer" style="font-size: 20px" @click="handleRowTrace(scope.row)"></i>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" width="100" prop="remark">
        <template slot-scope="scope">
          <el-popover
            v-if="scope.row.remark"
            placement="bottom"
            width="100"
            trigger="hover"
            :content="scope.row.remark"
          >
            <span slot="reference" style="cursor: pointer">[查看]</span>
          </el-popover>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <!-- 不通过理由-->
    <contentNotPassDialog ref="notPassPage"></contentNotPassDialog>
    <!-- 痕迹弹出框 -->
    <content-list-trace-dialog ref="traceDialog" :catalog-id="catalogId" @close="getList" :selected-contents="[]" />
    <!-- 内容编辑 -->
    <el-dialog title="" :visible="editorDialogShow" :fullscreen="true" :showClose="false">
      <cms-content-editor
        ref="editor"
        :editorParams="editorParams"
        @close="editorDialogClose"
        style="margin-top: -30px"
      ></cms-content-editor>
    </el-dialog>
  </div>
</template>
<script>
  import * as toDoApi from '@/api/toDo/toDo'
  import CMSContentEditor from '@/views/cms/contentcore/contentEditor'
  import contentListSearch from '@/views/cms/contentcore/contentListSearch'
  import Dict from '../../../system/dict/index'
  import showIconByCopyType from '@/views/cms/contentcore/showIconByCopyType'
  import contentNotPassDialog from '@/views/cms/contentcore/contentList/contentNotPassDialog'
  import contentListTraceDialog from '@/views/cms/contentcore/contentListTraceDialog'

  export default {
    dicts: ['CMSContentApproveStatus', 'CMSContentPublishStatus', 'CMSContentSearchRange'],
    name: 'list',
    components: {
      Dict,
      'cms-content-editor': CMSContentEditor,
      'content-list-search': contentListSearch,
      showIconByCopyType: showIconByCopyType,
      contentNotPassDialog: contentNotPassDialog,
      contentListTraceDialog: contentListTraceDialog,
    },
    data() {
      return {
        editorParams: {},
        editorDialogShow: false,
        contentList: [],
        moreQueryVisible: false,
        // 遮罩层
        loading: true,
        // 总条数
        total: 0,
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          title: '',
          approveStatus: '',
          contentStatus: '',
          beginTime: '',
          endTime: '',
          pageNum: 1,
          pageSize: 10,
        },
        catalogId: '',
      }
    },
    created() {
      this.getList()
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
    methods: {
      handleEdit(row) {
        this.openEditor(row.catalogId, row.contentId, row.contentType, row.approveId, row.copyType, row.siteName)
      },
      openEditor(catalogId, contentId, contentType = 'article', approveId = 0, copyType = 0, siteName) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
        }
        this.$nextTick(() => {
          this.$refs.editor.showMyInfoButton(siteName)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      getList() {
        this.loading = true
        this.queryParams.myContentFlag = 'Y'
        toDoApi.myContentList(this.queryParams).then(response => {
          this.contentList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleQuery() {
        this.queryParams.pageNum = 1
        this.getList()
      },
      openNotPassPage(row) {
        if (row.approveStatus === 2) {
          this.$refs.notPassPage.show(row)
        }
      },
      handlePreview(contentId) {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
      },
      // 点击痕迹
      handleRowTrace(row) {
        this.catalogId = row.catalogId
        this.$refs.traceDialog.open(row.contentId)
      },
    },
  }
</script>
<style scoped>
  .reasonTitle {
    display: inline-block;
    width: 45%;
    text-align: right;
    margin-right: 10px;
    padding-right: 20px;
    line-height: 40px;
  }
  .reasonInfo {
    display: inline-block;
    line-height: 40px;
    width: calc(55% - 10px);
  }
</style>
