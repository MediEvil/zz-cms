<template>
  <el-dialog title="流程跟踪" :visible.sync="open" width="1000px" @close="close" append-to-body style="margin-top: 5vh">
    <div style="height: 550px; overflow-y: auto">
      <el-descriptions title="" :column="2" style="background-color: #999999">
        <el-descriptions-item label="申请名称"
          ><span style="color: #aa1111"
            >{{ form.title }}( {{ form.siteName }},{{ form.catalogName }})</span
          ></el-descriptions-item
        >
        <el-descriptions-item label="对应流程">{{ form.approveName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ form.applyBy }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <div v-for="item in dict.type.processStatus" :key="item.label">
            <span v-if="form.processStatus == item.value">
              {{ item.label }}
            </span>
          </div>
          <!--        <dict-tag :options="dict.type.processStatus" :value="form.processStatus" style="display: inline-block" />-->
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ form.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ form.finishTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="form.processStatus == 3">
          <span v-if="form.processHour">{{ form.processDay }}天（{{ form.processHour }}小时）</span>
        </el-descriptions-item>
        <el-descriptions-item label="处理结果" v-if="form.processStatus == 3">
          <div v-for="item in dict.type.processResult" :key="item.label">
            <span v-if="form.processResult == item.value">
              {{ item.label }}
            </span>
          </div>
          <!--        <dict-tag :options="dict.type.processResult" :value="form.processResult" style="display: inline-block" />-->
        </el-descriptions-item>
      </el-descriptions>
      <el-table
        :data="form.detailVOList"
        :span-method="arraySpanMethod"
        :cell-style="cellStyle"
        border
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="nodeName" label="办理环节名称" align="center"></el-table-column>
        <el-table-column prop="acceptanceTime" label="受理时间" align="center"> </el-table-column>
        <el-table-column prop="processingTime" label="处理时间" align="center"> </el-table-column>
        <el-table-column prop="yijian" label="回复意见" width="300">
          <template slot-scope="scope">
            <div v-if="scope.row.approveOperate || scope.row.approveOperate === 0">
              (<span style="color: #aa1111">
                <dict-tag
                  :options="dict.type.approveOperate"
                  :value="scope.row.approveOperate"
                  style="display: inline-block" /></span
              >)
              <span v-if="scope.row.approveOperate !== 5"
                >{{ scope.row.processingTime }} {{ scope.row.processingBy }}:{{ scope.row.remark }}</span
              >
              <span v-else>本环节处理人:{{ scope.row.toProcessBy.slice(0, -1) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="file" label="附件" align="center"> </el-table-column>
      </el-table>
      <div>
        <span style="display: inline-block; width: 20px; height: 10px; background-color: #dadada"></span>
        <span style="display: inline-block; margin-right: 15px">已处理环节</span>
        <span style="display: inline-block; width: 20px; height: 10px; background-color: #ffa538"></span>
        <span style="display: inline-block; margin-right: 15px">正在处理环节</span>
        <span style="display: inline-block; width: 20px; height: 10px"></span>
        下一环节
      </div>
    </div>
    <div slot="footer" class="dialog-footer">
      <el-button @click="show(contentApproveId)">刷新</el-button>
      <el-button @click="close()">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import * as toDoApi from '@/api/toDo/toDo'
  export default {
    dicts: ['approveOperate', 'processStatus', 'processResult'],
    name: 'flowTrack',
    data() {
      return {
        open: false,
        form: {},
        contentApproveId: '',
      }
    },
    methods: {
      show(contentApproveId) {
        this.contentApproveId = contentApproveId
        this.open = true
        toDoApi.approveTrack(contentApproveId).then(res => {
          this.form = res.data
          const arr = []
          const ob = { nodeName: '↓' }
          this.form.detailVOList.forEach((item, index) => {
            if (index === this.form.detailVOList.length - 1) {
              arr.push(item)
            } else {
              arr.push(item)
              arr.push(ob)
            }
          })
          this.form.detailVOList = arr
        })
      },
      close() {
        this.open = false
      },
      // 设置单元格颜色
      cellStyle({ row, column, rowIndex, columnIndex }) {
        if (column.label == '办理环节名称' && row.nodeName !== '↓') {
          // approveOperate = 5 待处理环节
          if (row.approveOperate !== 5) {
            // 下一环节(最后一条无受理时间) 白底
            if (row.acceptanceTime == null && rowIndex == this.form.detailVOList.length - 1) {
              return `background-color:#FFFFFF`
            } else {
              return `background-color:#DADADA`
            }
            console.log(row, 'row')
          } else {
            return `background-color:#FFA538`
          }
        }
        if (column.label == '办理环节名称' && row.nodeName === '↓') {
          return `color:#AA1111`
        }
      },
      // 设置表格合并列
      arraySpanMethod({ row, column, rowIndex, columnIndex }) {
        //横向合并
        if (row.name === '↓') {
          //从第二列开始
          if (columnIndex === 1) {
            //两个参数：竖着合并几位，横向合并几位
            return [1, 4]
          }
        }
      },
    },
  }
</script>

<style scoped>
  /deep/.el-tag.el-tag--success {
    /*color: #A8A297;*/
    /*background-color: #e7faf0;*/
    /*border-color: #d0f5e0;*/
  }
</style>
