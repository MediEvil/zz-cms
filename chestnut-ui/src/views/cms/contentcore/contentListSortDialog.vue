<template>
  <el-dialog
    title="信息排序"
    :visible.sync="sortDialogVisible"
    width="700px"
    :close-on-click-modal="false"
    append-to-body
    @close="close"
  >
    <div style="height: 650px">
      <template v-if="conditionSort">
        <div class="sort-search">
          从 <el-input v-model="queryParams.beginNumber" style="width: 60px; margin: 0 10px"></el-input> 到
          <el-input v-model="queryParams.endNumbers" style="width: 60px; margin: 0 10px"></el-input>
          <el-button type="primary" @click="loadSortList">检索</el-button>
        </div>

        <div class="sort-container">
          <el-table
            :data="sortList"
            ref="sortTable"
            size="small"
            class="sort-list"
            @row-click="handleRowClick"
            highlight-current-row
            :row-class-name="tableRowClassName"
          >
            <el-table-column align="center" label="创建时间" width="150" prop="createTime" />
            <el-table-column align="left" label="信息标题" prop="title" />
          </el-table>

          <div class="sort-button">
            <div>
              <el-tooltip :content="tip[0]" placement="top" class="mr20">
                <i class="el-icon-warning"></i>
              </el-tooltip>
              <el-button icon="el-icon-arrow-up" class="btn-style" @click="handleArriveUp"></el-button>
            </div>
            <div>到 <el-input v-model="arriveNumber" type="number" :min="1" class="ipt-style"></el-input></div>
            <div>
              <el-tooltip :content="tip[0]" placement="top" class="mr20">
                <i class="el-icon-warning"></i>
              </el-tooltip>
              <el-button icon="el-icon-arrow-down" class="btn-style" @click="handleArriveDown"></el-button>
            </div>
            <div>
              <el-tooltip :content="tip[1]" placement="top" class="mr20">
                <i class="el-icon-warning"></i>
              </el-tooltip>
              <el-button class="btn-style" @click="handleMoveUp">
                <img src="../../../assets/images/doubleUp.png" alt="" style="height: 14px" />
              </el-button>
            </div>
            <div>移 <el-input v-model="moveNumber" type="number" :min="1" class="ipt-style"></el-input></div>
            <div>
              <el-tooltip :content="tip[2]" placement="top" class="mr20">
                <i class="el-icon-warning"></i>
              </el-tooltip>
              <el-button class="btn-style" @click="handleMoveDown">
                <img src="../../../assets/images/doubleDown.png" alt="" style="height: 14px" />
              </el-button>
            </div>
          </div>
        </div>

        <div slot="footer" style="text-align: center; margin-top: 20px">
          <el-button type="primary" @click="handleOk">保存</el-button>
          <el-button @click="handleSortOpen">按字段排序</el-button>
          <el-button @click="close">取消</el-button>
        </div>
      </template>

      <template v-else>
        <div class="condition-box">
          <div class="condition-search">
            <el-select v-model="sortType" placeholder="请选择">
              <el-option v-for="item in sortTypeOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
            <div>
              <el-radio v-model="isAsc" :label="1">降序</el-radio>
              <el-radio v-model="isAsc" :label="0">升序</el-radio>
            </div>
          </div>

          <div class="condition-container">
            <div>说明: 栏目内信息按字段重新排序后，请手动发布该栏目!</div>
            <div style="margin-top: 30px">
              警告: 排序时间可能比较长，请耐心等待操作完成，如果中途关闭窗口，可能出现信息顺序混乱。
            </div>
          </div>

          <div class="conditon-progress"></div>

          <div slot="footer" style="text-align: center">
            <el-button type="primary" @click="handleSave">保存</el-button>
            <el-button @click="handleBack">返回</el-button>
          </div>
        </div>
      </template>
    </div>
  </el-dialog>
</template>

<script>
  import { getSortlist, reorder, sortByContents } from '@/api/contentcore/content'

  export default {
    name: 'contentListSortDialog',
    props: {
      selectedContents: {
        type: Array,
        default: [],
        required: false,
      },
    },
    data() {
      return {
        loading: false,
        sortDialogVisible: false,
        sortList: [],
        sortFlagList: [],
        queryParams: {
          beginNumber: undefined,
          endNumbers: undefined,
          catalogId: undefined,
        },
        tip: ['移到输入的序位号', '上移输入的位数', '下移输入的位数'],
        arriveNumber: undefined,
        moveNumber: 10,
        // 按条件排序
        conditionSort: true,
        sortType: 1,
        isAsc: 1,
        sortTypeOptions: [
          {
            value: 2,
            label: '请选择排序字段',
          },
          {
            value: 0,
            label: '显示时间',
          },
          {
            value: 1,
            label: '信息标题',
          },
        ],
        // 当前选中
        currentRow: null,
        currentIndex: null,
      }
    },
    methods: {
      open(cid) {
        this.sortDialogVisible = true
        this.queryParams.catalogId = cid
        this.loadSortList()
      },
      close() {
        this.sortDialogVisible = false
        this.conditionSort = true
        this.sortList = []
        this.sortType = 1
        this.isAsc = 1
        this.queryParams.beginNumber = undefined
        this.queryParams.endNumbers = undefined
        this.arriveNumber = undefined
        this.moveNumber = 10
        this.currentRow = null
        this.currentIndex = null
        this.$emit('ok')
      },
      // 排序列表数据
      loadSortList() {
        this.loading = true
        getSortlist(this.queryParams).then(response => {
          this.sortList = response.data
          this.sortFlagList = this.sortList.map(content => content.sortFlag)
          this.loading = false
        })
      },
      // 行选中
      handleRowClick(row) {
        this.currentRow = row
        this.currentIndex = row.index
      },
      // 给table 加 index
      tableRowClassName({ row, rowIndex }) {
        row.index = rowIndex + 1
      },
      // 向上移动到某个位置
      handleArriveUp() {
        if (this.checkSeleted()) return
        if (this.arriveNumber > this.currentIndex) {
          this.$message.error({
            message: '请输入小于所选位置的数值',
          })
          return
        }
        this.rowArrived()
      },
      // 向下移动到某个位置
      handleArriveDown() {
        if (this.checkSeleted()) return
        if (this.arriveNumber < this.currentIndex) {
          this.$message.error({
            message: '请输入大于所选位置的数值',
          })
          return
        }
        if (this.arriveNumber > this.sortList.length) {
          this.$message.error({
            message: '请输入小于内容列表的数值',
          })
          return
        }
        this.rowArrived()
      },
      rowArrived() {
        if (this.arriveNumber == 0) {
          this.$message.error({
            message: '移动值需为正整数',
          })
          return
        }
        let index = this.currentIndex // 当前索引
        let upDate = this.sortList[index - 1] // 提取当前操作项
        this.sortList.splice(index - 1, 1) // 删除操作项原位置
        this.sortList.splice(this.arriveNumber - 1, 0, upDate) //插入新位置
        this.currentIndex = this.arriveNumber
      },
      // 向上移动几个
      handleMoveUp() {
        this.rowMove('up')
      },
      // 向下移动几个
      handleMoveDown() {
        this.rowMove('down')
      },
      rowMove(type) {
        if (this.checkSeleted()) return
        let listLength = this.sortList.length //列表长度
        let index = Number(this.currentIndex) // 当前索引
        let moveNumber = Number(this.moveNumber) // 移动数量
        let upDate = this.sortList[index - 1] // 提取当前操作项
        this.sortList.splice(index - 1, 1) // 删除操作项原位置

        if (type == 'up') {
          if (index - moveNumber <= 0) {
            this.sortList.unshift(upDate)
            this.currentIndex = 1
          } else {
            this.sortList.splice(index - moveNumber - 1, 0, upDate) //插入新位置
            this.currentIndex = index - moveNumber
          }
        }
        if (type == 'down') {
          if (index + moveNumber > listLength) {
            this.sortList.push(upDate)
            this.currentIndex = listLength
          } else {
            this.sortList.splice(index + moveNumber - 1, 0, upDate) //插入新位置
            this.currentIndex = index + moveNumber
          }
        }
      },
      // 判断是否已经选中
      checkSeleted() {
        return this.currentIndex ? false : true
      },
      // 打开按条件排序
      handleSortOpen() {
        this.currentIndex = null
        this.currentRow = null
        this.conditionSort = false
      },
      handleBack() {
        this.conditionSort = true
        this.loadSortList()
      },
      // 保存按条件排序
      handleSave() {
        let queryParams = {
          catalogId: this.queryParams.catalogId,
          sortType: this.sortType,
          isAsc: this.isAsc,
        }
        reorder(queryParams).then(res => {})
      },
      // 排序
      handleOk() {
        let params = {
          contents: [],
        }
        this.sortList.map((item, index) => {
          params.contents.push({
            contentId: item.contentId,
            sortFlag: this.sortFlagList[index],
          })
        })
        sortByContents(params).then(res => {
          if (res.code == 200) {
            this.close()
            this.$emit('ok')
          }
        })
      },
    },
  }
</script>

<style lang="scss">
  .content-selector-dialog .top-icon {
    font-weight: bold;
    font-size: 12px;
    color: green;
  }

  .sort-search {
    width: 100%;
    padding-left: 100px;
  }

  .sort-container {
    height: 500px;
    display: flex;
    margin-top: 20px;

    .sort-list {
      height: 100%;
      width: 100%;
      flex: 1;
      border: 1px solid #eee;
    }

    .sort-button {
      width: 150px;
      padding: 30px 0;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      align-items: center;

      .btn-style {
        font-size: 18px;
        width: 60px;
        color: #000;
      }

      .ipt-style {
        width: 60px;
        margin-left: 16px;
      }

      .el-icon-warning {
        color: #409eff;
      }
    }
  }

  .condition-box {
    width: 100%;
    height: 100%;
    border: 1px solid #ccc;
    display: flex;
    flex-direction: column;
    padding-bottom: 10px;

    .condition-search {
      height: 100px;
      padding: 20px 80px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .condition-container {
      flex: 1;
      display: flex;
      flex-direction: column;
      margin-top: 100px;
      padding-left: 20px;
      color: #000;
      font-weight: bold;
      letter-spacing: 0.3px;
    }

    .conditon-progress {
      width: 100%;
      height: 180px;
    }
  }

  input::-webkit-outer-spin-button,
  input::-webkit-inner-spin-button {
    -webkit-appearance: none;
  }

  input[type='number'] {
    -moz-appearance: textfield;
  }
</style>
