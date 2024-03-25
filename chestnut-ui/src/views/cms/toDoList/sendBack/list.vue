<template>
  <div class="app-container">
    <el-row v-show="moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini">
        <el-row>
          <el-form-item label="申请名称" prop="contentName">
            <el-input v-model="queryParams.contentName"></el-input>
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
    <el-row :gutter="24">
      <el-col :span="24" v-show="!moreQueryVisible" class="mb12">
        <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini" class="el-form-search">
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
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="contentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="60" align="center"></el-table-column>
      <el-table-column label="申请名称" prop="title" align="center">
        <template slot-scope="scope">
          <el-link @click="handleEdit(scope.row)" :title="scope.row.title" class="link-type">
            {{ scope.row.title }}({{ scope.row.siteName }},{{ scope.row.catalogName }})
          </el-link>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="180" align="center" prop="applyTime" />
      <el-table-column label="申请人" width="180" align="center" prop="applyBy" />
      <el-table-column label="处理状态" width="180" align="center" prop="processStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.processStatus" :value="scope.row.processStatus" />
        </template>
      </el-table-column>
      <el-table-column label="当前环节" align="center" width="180" prop="nodeName">
        <template slot-scope="scope">
          <el-link @click="processTrack(scope.row)" class="link-type">
            {{ scope.row.nodeName }}
          </el-link>
        </template>
      </el-table-column>
      <!--      <el-table-column label="转阅回复" align="center" width="180" prop="nodeName" />-->
      <!--      <el-table-column label="催办意见" align="center" width="180" prop="nodeName" />-->
      <el-table-column label="预览" align="center" width="120" prop="preview">
        <template slot-scope="scope">
          <img
            src="@/assets/images/preview.png"
            style="width: 16px; cursor: pointer"
            class="behind-img"
            @click="handlePreview(scope.row.contentId)"
          />
        </template>
      </el-table-column>
      <el-table-column label="转到栏目" align="center" width="120" prop="catalogName">
        <template slot-scope="scope">
          <i class="el-icon-aim" style="cursor: pointer" @click="toClounm(scope.row)"></i>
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
    <!-- 转到栏目弹窗-->
    <el-dialog :visible.sync="cmsContentListVisible" width="1500px" append-to-body @close="closeDialog">
      <div style="height: 700px; overflow-y: auto">
        <cms-content-list :cid="selectedCatalogId" v-if="selectedCatalogId != ''"></cms-content-list>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">关闭</el-button>
      </div>
    </el-dialog>
    <!--    流程跟踪-->
    <process-track ref="processTrack"></process-track>
    <!-- 内容编辑 -->
    <el-dialog title="" :visible="editorDialogShow" v-if="editorDialogShow" :fullscreen="true" :showClose="false">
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
  import CMSContentList from '@/views/cms/contentcore/contentList'
  import CMSContentEditor from '@/views/cms/contentcore/contentEditor'
  import processTrack from '@/views/cms/toDoList/components/processTrack'

  export default {
    dicts: ['processStatus'],
    name: 'list',
    components: {
      'cms-content-list': CMSContentList,
      'cms-content-editor': CMSContentEditor,
      processTrack: processTrack,
    },
    data() {
      return {
        editorParams: {},
        editorDialogShow: false,
        cmsContentListVisible: false,
        selectedCatalogId: '',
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
          beginTime: '',
          endTime: '',
          pageNum: 1,
          pageSize: 10,
        },
        menuItem: {},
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
      },
      handleEdit(row) {
        this.openEditor(
          row.catalogId,
          row.contentId,
          row.contentType,
          row.approveId,
          row.copyType,
          row.contentApproveId,
          row.siteName,
          row.nodeLevel,
          row.processStatus,
        )
      },
      openEditor(
        catalogId,
        contentId,
        contentType = 'article',
        approveId = 0,
        copyType = 0,
        contentApproveId,
        siteName,
        nodeLevel,
        processStatus,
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
          this.$refs.editor.showSendBackButton(contentApproveId, siteName, nodeLevel, processStatus, true)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      getList() {
        this.loading = true
        toDoApi.returnApproveList(this.queryParams).then(response => {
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
      // 预览
      handlePreview(contentId) {
        let routeData = this.$router.resolve({
          path: '/cms/preview',
          query: { type: 'content', dataId: contentId },
        })
        window.open(routeData.href, '_blank')
      },
      // 转到栏目
      toClounm(row) {
        if (row.siteId !== localStorage.getItem('CurrentSite')) {
          this.$alert('请切换到对应网站', {
            confirmButtonText: '确定',
          })
        } else {
          this.selectedCatalogId = row.catalogId
          this.cmsContentListVisible = true
          this.$store.dispatch('dynamicMenu/setCatalog', { id: this.selectedCatalogId })
        }
      },
      closeDialog() {
        this.cmsContentListVisible = false
        this.$router.push({ path: '/information/management' })
      },
      handleSelectionChange() {},
      processTrack(row) {
        this.$refs.processTrack.show(row.contentApproveId)
      },
    },
  }
</script>
<style scoped></style>
