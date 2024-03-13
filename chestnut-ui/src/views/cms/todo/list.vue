<template>
  <div class="app-container">
    <el-row v-show="moreQueryVisible">
      <el-form :model="queryParams" ref="queryForm" :inline="true" size="mini">
        <el-row>
          <el-form-item label="申请名称" prop="flowName">
            <el-input v-model="queryParams.flowName"></el-input>
          </el-form-item>
          <el-form-item label="申请时间" prop="flowName">
            <el-date-picker
              v-model="queryParams.dateTimeRange"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            >
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" icon="el-icon-search" @click="handleQuery">检索</el-button>
              <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
              <el-button @click="moreQueryVisible = false">返回</el-button>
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
          <el-form-item prop="flowName">
            <el-input v-model="queryParams.flowName" placeholder="请输入关键字"> </el-input>
          </el-form-item>
          <el-form-item>
            <el-button-group>
              <el-button type="primary" icon="el-icon-search" @click="handleQuery">检索</el-button>
              <el-button type="default" @click="moreQueryVisible = true">高级检索</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>
    <el-table :key="reload" v-loading="loading" :data="contentList" border @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="40"></el-table-column>
      <el-table-column label="申请名称" prop="catalogName">
        <template slot-scope="scope">
          <span class="cursor-pointer" @click="">22222</span>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="180" align="center" prop="catalogName" />
      <el-table-column label="申请人" width="180" align="center" prop="catalogName" />
      <el-table-column label="处理状态" width="180" align="center" prop="catalogName" />
      <el-table-column label="当前环节" align="center" width="180" prop="catalogName" />
      <el-table-column v-if="colData[0].istrue" label="转阅回复" align="center" width="180" prop="catalogName" />
      <el-table-column v-if="colData[1].istrue" label="催办意见" align="center" width="180" prop="catalogName" />
      <el-table-column v-if="colData[2].istrue" label="预览" align="center" width="180" prop="catalogName" />
      <el-table-column v-if="colData[3].istrue" label="转到栏目" align="center" width="180" prop="catalogName" />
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
  </div>
</template>
<script>
  export default {
    name: 'list',
    components: {},
    data() {
      return {
        moreQueryVisible: false,
        // 遮罩层
        loading: true,
        // 总条数
        total: 0,
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          flowName: '',
          status: '',
          dateTimeRange: '',
          pageNum: 1,
          pageSize: 10,
          test: '',
        },
        multipleSelection: [],
        // colData中列出表格中的每一列，默认都展示
        colData: [
          { title: '转阅回复', istrue: true },
          { title: '催办意见', istrue: true },
          { title: '预览', istrue: true },
          { title: '转到栏目', istrue: true },
        ],
        // 多选框的列表，列出表格的每一列
        checkBoxGroup: ['转阅回复', '催办意见', '预览', '转到栏目'],
        // 当前选中的多选框，代表当前展示的列
        checkedColumns: ['转阅回复', '催办意见', '预览', '转到栏目'],
        reload: null,
      }
    },
    watch: {},
    created() {
      this.getList()
    },
    methods: {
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
        // getContentIndexList(this.queryParams).then(response => {
        // this.contentList = response.data.rows
        this.contentList = [
          { flowName: '1', status: '通过', publish: '已发布' },
          { flowName: '2', status: '不通过', publish: '已修改' },
          { flowName: '3', status: '审核中', publish: '未发布' },
          { flowName: '4', status: '未申请', publish: '已撤稿' },
          { flowName: '5', status: '不通过', publish: '已撤稿' },
        ]
        // this.total = parseInt(response.data.total)
        this.total = this.contentList.length
        this.loading = false
        // })
      },
      handleQuery() {
        console.log(this.queryParams)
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
      resetQuery() {
        this.resetForm('queryForm')
        this.handleQuery()
      },
      handleSelectionChange(val) {
        this.multipleSelection = val
      },
    },
  }
</script>
<style scoped>
  .cursor-pointer {
    cursor: pointer;
  }
</style>
