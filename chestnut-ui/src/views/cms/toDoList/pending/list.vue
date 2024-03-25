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
      <el-col :span="12" class="mb12">
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button size="mini" @click="batchPass">批量通过</el-button>
            <el-button size="mini" @click="batchTermination">批量中止</el-button>
            <el-button size="mini" @click="openDialogPage">可见栏</el-button>
          </el-col>
        </el-row>
      </el-col>
      <el-col :span="12" v-show="!moreQueryVisible">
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
    <el-table :key="reload" v-loading="loading" :data="contentList" @selection-change="handleSelectionChange">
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
      <!--      <el-table-column v-if="colData[0].istrue" label="转阅回复" align="center" width="180" prop="catalogName" />-->
      <!--      <el-table-column v-if="colData[1].istrue" label="催办意见" align="center" width="180" prop="catalogName" />-->
      <el-table-column v-if="colData[0].istrue" label="预览" align="center" width="120" prop="catalogName">
        <template slot-scope="scope">
          <img
            src="@/assets/images/preview.png"
            style="width: 16px; cursor: pointer"
            class="behind-img"
            @click="handlePreview(scope.row.contentId)"
          />
        </template>
      </el-table-column>
      <el-table-column v-if="colData[1].istrue" label="转到栏目" align="center" width="120" prop="catalogName">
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
    <!-- 可见栏-->
    <el-dialog title="可见栏" :visible.sync="open" width="500px" append-to-body style="margin-top: 30vh">
      <el-checkbox-group v-model="checkedColumns" size="mini">
        <el-checkbox v-for="item in checkBoxGroup" :key="item" :label="item" :value="item"></el-checkbox>
      </el-checkbox-group>
      <div slot="footer" class="dialog-footer">
        <el-button @click="setColunms">提交</el-button>
        <el-button @click="open = false">关闭</el-button>
      </div>
    </el-dialog>
    <!-- 转到栏目弹窗-->
    <el-dialog :visible.sync="cmsContentListVisible" width="1500px" append-to-body @close="closeDialog">
      <div style="height: 700px; overflow-y: auto">
        <cms-content-list ref="contentList" :cid="selectedCatalogId" v-if="selectedCatalogId != ''"></cms-content-list>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">关闭</el-button>
      </div>
    </el-dialog>
    <!--    流程跟踪-->
    <process-track ref="processTrack"></process-track>
    <!-- 内容编辑 -->
    <el-dialog title="" :visible.sync="editorDialogShow" v-if="editorDialogShow" :fullscreen="true" :showClose="false">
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
        batchParams: {
          contentApproveIds: [],
          approveOperate: undefined,
        },
        editorParams: {},
        editorDialogShow: false,
        selectedCatalogId: '',
        cmsContentListVisible: false,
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
        multipleSelection: [],
        // colData中列出表格中的每一列，默认都展示
        colData: [
          // { title: '转阅回复', istrue: true },
          // { title: '催办意见', istrue: true },
          { title: '预览', istrue: true },
          { title: '转到栏目', istrue: true },
        ],
        // 多选框的列表，列出表格的每一列
        // checkBoxGroup: ['转阅回复', '催办意见', '预览', '转到栏目'],
        checkBoxGroup: ['预览', '转到栏目'],
        // 当前选中的多选框，代表当前展示的列
        // checkedColumns: ['转阅回复', '催办意见', '预览', '转到栏目'],
        checkedColumns: ['预览', '转到栏目'],
        reload: null,
      }
    },
    watch: {},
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
          row.processStatus,
        )
      },
      openEditor(
        catalogId,
        contentId,
        contentType,
        approveId = 0,
        copyType = 0,
        contentApproveId,
        siteName,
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
          this.$refs.editor.showPendingButton(contentApproveId, siteName, processStatus, true)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      // 可见栏
      setColunms() {
        let arr = this.checkBoxGroup.filter(i => !this.checkedColumns.includes(i))
        this.colData.filter(i => {
          if (arr.indexOf(i.title) != -1) {
            i.istrue = false
          } else {
            i.istrue = true
          }
        })
        this.reload = Math.random()
        this.open = false
      },
      getList() {
        this.loading = true
        toDoApi.toDolist(this.queryParams).then(response => {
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
      batchPass() {
        if (this.multipleSelection.length === 0) {
          this.$message.warning('请选择要操作的申请。')
        } else {
          this.$confirm('您确定要批量通过这' + this.multipleSelection.length + '条记录吗?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          })
            .then(() => {
              const ids = []
              this.multipleSelection.forEach(item => {
                ids.push(item.contentApproveId)
              })
              this.batchParams.contentApproveIds = ids
              this.batchParams.approveOperate = 2
              toDoApi.batchApprove(this.batchParams).then(() => {
                this.getList()
              })
              this.$message({
                type: 'success',
                message: '操作成功!',
              })
            })
            .catch(() => {
              this.$message({
                type: 'info',
                message: '已取消操作。',
              })
            })
        }
      },
      batchTermination() {
        if (this.multipleSelection.length === 0) {
          this.$message.warning('请选择要操作的申请。')
        } else {
          this.$confirm('您确定要批量中止这' + this.multipleSelection.length + '条记录吗?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          })
            .then(() => {
              const ids = []
              this.multipleSelection.forEach(item => {
                ids.push(item.contentApproveId)
              })
              this.batchParams.contentApproveIds = ids
              this.batchParams.approveOperate = 3
              toDoApi.batchApprove(this.batchParams).then(() => {
                this.getList()
              })
              this.$message({
                type: 'success',
                message: '操作成功!',
              })
            })
            .catch(() => {
              this.$message({
                type: 'info',
                message: '已取消操作。',
              })
            })
        }
      },
      openDialogPage() {
        this.open = true
      },
      handleSelectionChange(val) {
        this.multipleSelection = val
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
      processTrack(row) {
        this.$refs.processTrack.show(row.contentApproveId)
      },
    },
  }
</script>
<style scoped></style>
