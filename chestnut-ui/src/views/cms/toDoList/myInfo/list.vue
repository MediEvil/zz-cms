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
          <span @click="openNotPassPage(scope.row)">
            <dict-tag :options="dict.type.CMSContentApproveStatus" :value="scope.row.approveStatus" />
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
      <!--      <el-table-column label="痕迹" align="center" width="60" prop="catalogName" />-->
      <el-table-column label="备注" align="center" width="100" prop="remark" />
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <!-- 不通过理由-->
    <el-dialog title="不通过理由" :visible.sync="open" width="500px" append-to-body style="margin-top: 30vh">
      <div style="width: 400px; margin: 0 auto; line-height: 28px">
        <div>
          <span class="reasonTitle">审核人</span><span class="reasonInfo">{{ dialogForm.approveBy }}</span>
        </div>
        <div>
          <span class="reasonTitle">时间</span><span class="reasonInfo">{{ dialogForm.approveTime }}</span>
        </div>
        <div>
          <span class="reasonTitle">理由</span><span class="reasonInfo">{{ dialogForm.approveRejectRemark }}</span>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关闭</el-button>
      </div>
    </el-dialog>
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

  export default {
    dicts: ['CMSContentApproveStatus', 'CMSContentPublishStatus', 'CMSContentSearchRange'],
    name: 'list',
    components: {
      Dict,
      'cms-content-editor': CMSContentEditor,
      'content-list-search': contentListSearch,
      showIconByCopyType: showIconByCopyType,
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
        // 表单参数
        dialogForm: {},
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
        console.log(row)
        if (row.approveStatus === 2) {
          this.dialogForm = row
          this.open = true
        }
      },
      handlePreview(contentId) {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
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
    padding-right: 3px;
  }
  .reasonInfo {
    display: inline-block;
    width: calc(55% - 10px);
  }
</style>
