<template>
  <div class="app-container">
    <el-row v-show="moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini">
        <el-row>
          <el-form-item label="申请名称" prop="contentName">
            <el-input v-model="queryParams.contentName"></el-input>
          </el-form-item>
          <el-form-item label="处理状态" prop="processStatus">
            <el-select v-model="queryParams.processStatus" clearable style="width: 120px">
              <el-option
                v-for="dict in dict.type.processStatus"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="申请时间" prop="applyTime">
            <el-date-picker v-model="queryParams.begin" type="date" value-format="yyyy-MM-dd" placeholder="选择日期">
            </el-date-picker>
            -
            <el-date-picker v-model="queryParams.end" type="date" value-format="yyyy-MM-dd" placeholder="选择日期">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" @click="handleQuery">检索</el-button>
              <el-button @click="goBack()">返回</el-button>
            </el-button-group>
          </el-form-item>
        </el-row>
      </el-form>
    </el-row>
    <el-row :gutter="24" v-show="!moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini" class="el-form-search mb12">
        <el-form-item prop="contentName">
          <el-input v-model="queryParams.contentName" placeholder="请输入关键字"> </el-input>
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
      <el-table-column label="申请名称" align="center" prop="title">
        <template slot-scope="scope">
          <el-link @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}({{ scope.row.siteName }},{{ scope.row.catalogName }})
          </el-link>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="180" align="center" prop="applyTime" />
      <el-table-column label="申请人" width="180" align="center" prop="applyBy" />
      <el-table-column label="处理状态" width="120" align="center" prop="processStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.processStatus" :value="scope.row.processStatus" />
        </template>
      </el-table-column>
      <el-table-column label="当前环节" width="180" align="center" prop="nodeName">
        <template slot-scope="scope">
          <el-link @click="processTrack(scope.row)" class="link-type">
            {{ scope.row.nodeName }}
          </el-link>
        </template>
      </el-table-column>
      <!--      <el-table-column label="转阅回复" align="center" width="180" prop="catalogName" />-->
      <el-table-column label="预览" align="center" width="60" prop="catalogName">
        <template slot-scope="scope">
          <img
            src="@/assets/images/preview.png"
            style="width: 16px; cursor: pointer"
            class="behind-img"
            @click="handlePreview(scope.row.contentId)"
          />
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
    <el-dialog title="不通过理由" :visible.sync="open" width="500px" append-to-body style="margin-top: 30vh">
      <div style="width: 400px; margin: 0 auto; line-height: 28px">
        <div>
          <span class="reasonTitle">审核人</span><span class="reasonInfo">{{ dialogForm.status }}</span>
        </div>
        <div>
          <span class="reasonTitle">时间</span><span class="reasonInfo">{{ dialogForm.status }}</span>
        </div>
        <div><span class="reasonTitle">理由</span><span class="reasonInfo">理由理由理理由由</span></div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关闭</el-button>
      </div>
    </el-dialog>
    <!--    流程跟踪-->
    <process-track ref="processTrack"></process-track>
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
  import processTrack from '@/views/cms/toDoList/components/processTrack'

  export default {
    dicts: ['processStatus'],
    name: 'list',
    components: {
      'cms-content-editor': CMSContentEditor,
      processTrack: processTrack,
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
          contentName: '',
          processStatus: '',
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
    methods: {
      goBack() {
        this.moreQueryVisible = false
        this.resetForm('queryForm')
        this.queryParams.begin = undefined
        this.queryParams.end = undefined
        this.queryParams.processStatus = undefined
      },
      handleEdit(row) {
        this.openEditor(
          row.catalogId,
          row.contentId,
          row.contentType,
          row.approveId,
          row.copyType,
          row.siteName,
          row.contentApproveId,
        )
      },
      openEditor(
        catalogId,
        contentId,
        contentType = 'article',
        approveId = 0,
        copyType = 0,
        siteName,
        contentApproveId,
      ) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
        }
        this.$nextTick(() => {
          this.$refs.editor.showDoneButton(contentApproveId, siteName)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      getList() {
        this.loading = true
        toDoApi.finishApproveList(this.queryParams).then(response => {
          this.contentList = response.data.rows
          this.total = parseInt(response.data.total)
          this.loading = false
        })
      },
      handleQuery() {
        this.queryParams.beginTime = this.queryParams.begin ? this.queryParams.begin + ' 00:00:00' : undefined
        this.queryParams.endTime = this.queryParams.end ? this.queryParams.end + ' 23:59:59' : undefined
        this.queryParams.pageNum = 1
        this.getList()
      },
      openNotPassPage(row) {
        this.dialogForm = row
        this.open = true
      },
      handlePreview(contentId) {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
      },
      processTrack(row) {
        this.$refs.processTrack.show(row.contentApproveId)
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
