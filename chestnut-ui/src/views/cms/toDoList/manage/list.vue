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
      <el-table-column label="申请人" width="150" align="center" prop="applyBy" />
      <el-table-column label="申请时间" width="180" align="center" prop="applyTime" />
      <el-table-column label="处理状态" width="120" align="center" prop="processStatus">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.processStatus" :value="scope.row.processStatus" />
        </template>
      </el-table-column>
      <!--      <el-table-column label="处理结果" width="120" align="center" prop="processStatus">-->
      <!--        <template slot-scope="scope">-->
      <!--&lt;!&ndash;          <dict-tag :options="dict.type.processStatus" :value="scope.row.processStatus" />&ndash;&gt;-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <!--      <el-table-column label="催办申请" align="center" width="100" prop="nodeName">-->
      <!--        <template slot-scope="scope">-->
      <!--          <i class="el-icon-message-solid" @click="" ></i>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <!--      <el-table-column label="暂停/恢复" align="center" width="100" prop="nodeName">-->
      <!--        <template slot-scope="scope">-->
      <!--          <i class="el-icon-circle-close" @click=""></i>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <!--      <el-table-column label="删除申请" align="center" width="100" prop="nodeName">-->
      <!--        <template slot-scope="scope">-->
      <!--          <i class="el-icon-error" @click=""></i>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <!--      <el-table-column label="重新启动" align="center" width="100" prop="nodeName">-->
      <!--        <template slot-scope="scope">-->
      <!--          <i class="el-icon-refresh" @click=""></i>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <el-table-column label="当前环节" align="center" width="150" prop="nodeName">
        <template slot-scope="scope">
          <el-link @click="processTrack(scope.row)" class="link-type">
            {{ scope.row.nodeName }}
          </el-link>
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
        )
      },
      openEditor(catalogId, contentId, contentType, approveId = 0, copyType = 0, contentApproveId, siteName) {
        this.editorDialogShow = true
        this.editorParams = {
          catalogId,
          contentId,
          contentType,
          approveId,
          copyType,
        }
        this.$nextTick(() => {
          this.$refs.editor.showManageButton(contentApproveId, siteName)
        })
      },
      editorDialogClose() {
        this.editorDialogShow = false
        this.getList()
      },
      getList() {
        this.loading = true
        toDoApi.approveManagementList(this.queryParams).then(response => {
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
        }
      },
      closeDialog() {
        this.cmsContentListVisible = false
        this.$router.push({ path: '/information/information/management' })
      },
      processTrack(row) {
        this.$refs.processTrack.show(row.contentApproveId)
      },
    },
  }
</script>
<style scoped></style>
