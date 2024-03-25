<template>
  <!-- 导出对话框 -->
  <el-dialog :visible.sync="traceDialogVisible" append-to-body title="信息痕迹" width="700px" @close="close">
    <div class="trace-search">
      源记录
      <el-autocomplete v-model="startTrace" style="width: 180px; margin: 0 20px 0 8px" :disabled="true">
        <i class="el-icon-error el-input__icon" slot="suffix" @click="handleDelete('start')" />
      </el-autocomplete>
      目标记录
      <el-autocomplete v-model="endTrace" style="width: 180px; margin: 0 20px 0 8px" :disabled="true">
        <i class="el-icon-error el-input__icon" slot="suffix" @click="handleDelete()" />
      </el-autocomplete>
      <el-button type="primary" @click="handleContrast">对比</el-button>
    </div>

    <el-table v-loading="loading" ref="traceTable" :data="traceList" size="mini" style="margin-top: 20px" height="400">
      <el-table-column label="操作人" prop="operName" align="left" />
      <el-table-column label="操作时间" prop="operTime" align="center" />
      <el-table-column label="操作" prop="title" align="center" />

      <el-table-column label="查看备份" width="100" align="center">
        <template slot-scope="scope">
          <div class="svg-style" v-if="scope.row.content" @click="handleLook(scope.row)">
            <i class="el-icon-document"></i>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="加入对比" width="100" align="center">
        <template slot-scope="scope">
          <div class="svg-style" v-if="scope.row.content" @click="handleJoin(scope.row, scope.$index)">
            <i class="el-icon-s-promotion"></i>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="loadTraceList"
      layout="total, prev, pager, next"
    />

    <el-dialog
      title="信息痕迹"
      :visible.sync="contrastListDialog"
      @close="contrastListDialog = false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      append-to-body
      width="700px"
    >
      <div class="list-container">
        <div v-for="(name, key) in listProperties" :key="key" class="trace-list">
          <div class="list-name">{{ name }}</div>
          <div class="list-text">
            <span v-html="resultMap[key]"></span>
          </div>
        </div>
      </div>
      <div slot="footer">
        <el-button type="primary" @click="(contrastListDialog = false), (dataList = [])">关闭</el-button>
      </div>
    </el-dialog>
  </el-dialog>
</template>

<script>
  import { getTraceList } from '@/api/contentcore/content'
  import { diffChars } from 'diff'

  export default {
    name: 'contentListTraceDialog',
    mounted() {
      const style = document.createElement('style')
      style.type = 'text/css'
      style.innerHTML = `
        .addition {
        color: red;
      }

      .deletion {
        color: grey;
        text-decoration: line-through;
      }
      `
      document.head.appendChild(style)
    },
    props: {
      catalogId: {
        type: [String, Number],
        required: true,
      },
    },
    data() {
      return {
        loading: false,
        traceDialogVisible: false,
        startTrace: undefined,
        endTrace: undefined,
        // 列表数据
        traceList: [],
        // 需要对比的数据
        compareList: [],
        // 具体的列表数据
        dataList: [],
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          contentId: undefined,
        },
        total: 0,
        contrastListDialog: false,
        listProperties: {
          title: '标题',
          subTitle: '副标题',
          quoteTitle: '引题',
          linkTitle: '链接标题',
          content: '文章正文',
          displayTime: '显示时间',
          author: '作者',
          source: '来源',
          editor: '录入人',
          keyword: '关键字',
          abstract: '摘要',
          logo: '图片',
          audio: '视频',
          animation: '动画',
          file: '附件',
          createTime: '创建时间',
          a: '有效期起始日期', // 占位
          b: '有效期截止日期', // 占位
          approveBy: '审核人',
          publishDate: '发布时间',
          c: '置顶截止日期', // 占位
          d: '主题分类名称', // 占位
          e: '体裁分类名称', // 占位
          f: '信息类别编号', // 占位
          informationDisclosureFlag: '公开方式',
          g: '文件编号', // 占位
          h: '成文日期', // 占位
          i: '公开时限', // 占位
          j: '审核程序', // 占位
          k: '政府信息公开', // 占位
          l: '信息顺序号', // 占位
          m: '发布机构', // 占位
        },
        resultMap: [],
      }
    },
    methods: {
      setResultList(text1, text2, key) {
        text1 = text1 ? text1 : ''
        text2 = text2 ? text2 : ''
        const diff = diffChars(text1, text2)
        const diffOutput = diff
          .map(part => {
            let className = ''
            if (part.added) {
              className = 'addition'
            } else if (part.removed) {
              className = 'deletion'
            }
            return `<span class="${className}">${part.value}</span>`
          })
          .join('')
        this.resultMap[key] = diffOutput
      },

      open(contentId) {
        this.traceDialogVisible = true
        this.queryParams.contentId = contentId
        this.loadTraceList()
      },
      close() {
        this.startTrace = undefined
        this.endTrace = undefined
        this.traceList = []
        this.compareList = []
        this.dataList = []
        this.queryParams = {
          pageNum: 1,
          pageSize: 10,
          contentId: undefined,
        }
        this.contrastListDialog = false
        this.traceDialogVisible = false
      },
      loadTraceList() {
        getTraceList(this.queryParams).then(res => {
          this.traceList = res.data.rows
          this.total = parseInt(res.data.total)
        })
      },
      handleDelete(type) {
        if (type == 'start') {
          this.startTrace = undefined
          this.compareList[0] = undefined
        } else {
          this.endTrace = undefined
          this.compareList[1] = undefined
        }
      },
      handleLook(row) {
        this.contrastListDialog = true
        this.dataList = []
        this.dataList[0] = JSON.parse(row.content)
      },
      handleJoin(row, index) {
        if (row.operTime == this.startTrace || row.operTime == this.endTrace) {
          this.$message.error({
            message: '不可与自身对比',
          })
          return
        }
        if (this.startTrace == undefined) {
          this.startTrace = row.operTime
          this.compareList[0] = JSON.parse(row.content)
          this.compareList[0].index = index //index 用来比较 那一条是最新修改的 然后调整样式
        } else {
          this.endTrace = row.operTime
          this.compareList[1] = JSON.parse(row.content)
          this.compareList[1].index = index
        }
      },
      handleContrast() {
        if (this.startTrace == undefined || this.endTrace == undefined) {
          this.$message.error({
            message: '请添加需要对比的信息',
          })
          return
        }
        this.dataList = this.compareList
        let mapA = new Map(Object.entries(this.dataList[0]))
        let mapB = new Map(Object.entries(this.dataList[1]))
        let mapBase = new Map(Object.entries(this.listProperties))
        mapBase.forEach((val, key) => {
          this.setResultList(mapA.get(key), mapB.get(key), key)
        })
        this.contrastListDialog = true
      },
      handleStyle(current, compare, show) {
        if (this.dataList.length == 2) {
          if (show) {
            if (current.index < compare.index) {
              return 'color:red;'
            } else {
              return 'text-decoration: line-through;'
            }
          }
        }
      },
    },
  }
</script>

<style lang="scss">
  .trace-search {
    width: 100%;
  }

  .list-container {
    height: 540px;
    width: 100%;
    border: 1px solid #bbb;
    overflow-y: scroll;

    .trace-list {
      width: 100%;
      display: flex;
      align-items: center;
      border-bottom: 1px solid #bbb;

      .list-name {
        width: 150px;
        padding: 16px;
        color: #000;
      }

      .list-text {
        flex: 1;
        min-height: 50px;
        padding: 16px;
        color: #000;
        display: flex;
        align-items: center;
        border-left: 1px solid #bbb;
      }
    }
  }
</style>
