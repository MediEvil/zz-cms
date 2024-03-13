<template>
  <div>
    <el-form-item label="审核流程" prop="approveId">
      <el-select v-model="approveId" placeholder="plz choose" @change="handleApproveChange(approveId)">
        <el-option v-for="item in approveList" :key="item.id" :label="item.approveName" :value="item.id" />
      </el-select>
    </el-form-item>
    <el-form ref="form" :model="form" :rules="formRule">
      <el-table
        :data="form.approveNodeList"
        :row-class-name="rowClassName"
        style="width: calc(100% - 330px); margin-left: 165px"
      >
        <el-table-column label="节点名称" prop="nodeName" width="180" />
        <el-table-column label="节点处理人">
          <template slot-scope="scope">
            <el-form-item :prop="`approveNodeList[${scope.$index}].nameArr`" :rules="formRule.nameArr">
              <div style="margin-top: 20px">
                <el-input v-model="scope.row.nameArr">
                  <el-button slot="append" @click="openNodeHandler(scope.$index)">选择 </el-button>
                </el-input>
              </div>
            </el-form-item>
          </template>
        </el-table-column>
        <el-table-column prop="edit" width="120">
          <template slot="header">
            处理人权限
            <el-tooltip class="item" effect="dark" content="只对修改后待审的信息有效" placement="top">
              <i class="el-icon-info" style="color: #1a9aef; cursor: pointer"></i>
            </el-tooltip>
          </template>
          <template slot-scope="scope">
            <el-checkbox v-model="scope.row.editFlag" true-label="Y" false-label="N">允许修改</el-checkbox>
          </template>
        </el-table-column>
        <el-table-column prop="jigou" width="120">
          <template slot="header">
            同机构处理
            <el-tooltip
              class="item"
              effect="dark"
              content="勾选同机构处理，该流程节点只能由信息申请人的同机构用户处理，网站管理员，系统管理员除外"
              placement="top"
            >
              <i class="el-icon-info" style="color: #1a9aef; cursor: pointer"></i>
            </el-tooltip>
          </template>
          <template slot-scope="scope">
            <el-checkbox v-model="scope.row.sameDeptFlag" true-label="Y" false-label="N">同机构</el-checkbox>
          </template>
        </el-table-column>
      </el-table>
    </el-form>
    <!-- 节点处理人-->
    <catalog-info-approve-node-handler
      :open="nodeHandlerVisible"
      :index="nodeIndex"
      :objectList="objectList"
      @ok="saveNodeHandler"
      @close="closeNodeHandler"
    ></catalog-info-approve-node-handler>
  </div>
</template>

<script>
  import catalogInfoApproveNodeHandler from './catalogInfoApproveNodeOperatorSelectDialog'
  import { listApprove, getNode } from '@/api/approve/approve'
  export default {
    name: 'catalogInfoApprove',
    props: {
      id: {
        default: '',
        type: String,
      },
      nodeList: {
        default: () => [],
        type: Array,
      },
    },
    components: {
      catalogInfoApproveNodeHandler,
    },
    data() {
      const validNameArr = (rule, value, callback) => {
        // 不校验开始节点和结束节点
        const str = rule.field
        const regex = /\[(.*?)\]/g // 定义正则表达式，匹配中括号及其内部的任意字符（非贪婪模式）
        let index = regex.exec(str)[1]
        if (index == 0 || index == this.form.approveNodeList.length - 1) {
          callback()
        } else {
          if (value) {
            callback()
          } else {
            callback(new Error('请选择节点操作人'))
          }
        }
      }
      return {
        // 记录上一次的流程id和节点处理人列表
        originalId: '',
        originalNodeList: [],
        formRule: {
          nameArr: [{ validator: validNameArr }],
        },
        approveId: this.id,
        approveList: [],
        // 流程节点角标
        nodeIndex: null,
        objectList: [],
        nodeHandlerVisible: false,
        // 流程设置列表
        form: {
          approveNodeList: [],
        },
      }
    },
    mounted() {
      this.loadApproveList()
      this.fixUpObjectList()
    },
    watch: {
      id(newVal, oldVal) {
        if (newVal) {
          this.approveId = newVal
          this.originalId = newVal
          this.loadApproveList()
          this.fixUpObjectList()
        } else {
          this.originalId = oldVal
        }
      },
      'form.approveNodeList': {
        handler(newVal, oldVal) {
          this.$emit('approveNodeList', newVal, this.approveId)
        },
        deep: true, // 是否开启深度监听
        immediate: true, // 是否初始化时就执行一次
      },
    },
    methods: {
      validate() {
        let flag = null
        this.$refs.form.validate(valid => {
          if (valid) {
            flag = true
          } else {
            flag = false
          }
        })
        return flag
      },
      // 隐藏表格指定行（开始、结束节点）
      rowClassName: function ({ row }) {
        if (['开始节点', '结束节点'].includes(row.nodeName)) {
          return 'showRow'
        }
      },
      // 记录上一次节点处理人数据
      fixUpObjectList() {
        // todo (判断是为了初始化用nodeList，否则获取不到数据，待优化)
        if (this.nodeList.length > 0) {
          this.originalNodeList = this.nodeList
          // 深拷贝 为了不影响原数据
          this.form.approveNodeList = JSON.parse(JSON.stringify(this.nodeList))
        } else {
          this.form.approveNodeList = JSON.parse(JSON.stringify(this.originalNodeList))
        }
        this.form.approveNodeList.forEach(node => {
          if (node.objectList) {
            const arr = []
            node.objectList.forEach(item => {
              arr.push(item.objectName)
            })
            this.$set(node, 'nameArr', arr.join(','))
          }
        })
      },
      loadApproveList() {
        listApprove().then(response => {
          this.approveList = response.data.rows
        })
      },
      handleApproveChange(approveId) {
        if (approveId === this.originalId) {
          this.fixUpObjectList()
        } else {
          getNode(approveId).then(response => {
            this.form.approveNodeList = response.data
          })
        }
      },
      openNodeHandler(index) {
        this.nodeIndex = index
        if (this.form.approveNodeList[index].objectList) {
          this.objectList = this.form.approveNodeList[index].objectList
        } else {
          this.objectList = []
        }
        this.nodeHandlerVisible = true
      },
      closeNodeHandler() {
        this.nodeHandlerVisible = false
      },
      /**
       * str 拼好的回显名称
       * index 角标
       * list 实际数组
       */
      saveNodeHandler(str, index, list) {
        console.log(list, 'list')
        this.$set(this.form.approveNodeList[index], 'nameArr', str)
        this.form.approveNodeList[index].objectList = list
        this.nodeHandlerVisible = false
      },
    },
  }
</script>

<style scoped>
  /deep/ .showRow {
    display: none;
  }
</style>
