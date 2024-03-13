<template>
  <div>
    <!-- 设置流程节点对话框 -->
    <el-dialog :visible.sync="visible" title="流程节点设置" width="960px">
      <el-row :gutter="24">
        <el-col :span="12">
          <div class="border-style">
            <div v-for="item in nodeList">
              <div :class="nodeCssClass(item.nodeType)" @click="refreshCurrentNode(item)">{{ item.nodeName }}</div>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="border-style">
            <approve-node-form
              v-show="showNodeDetail"
              ref="currentNodeForm"
              v-bind="$attrs"
              :form="currentNode"
              :is-current-node-type-approve="isCurrentNodeTypeApprove"
            />
            <!--              todo: 这个保存 fix在最下面-->
            <div style="width: 200px; float: right; text-align: right; margin-right: 10px">
              <el-button v-show="isCurrentNodeTypeApprove" type="primary" @click="handleEditNode">保存 </el-button>
              <el-popconfirm title="确定删除此节点吗？" @confirm="handleDeleteNode">
                <el-button slot="reference" v-show="isCurrentNodeTypeApprove" type="default">删除 </el-button>
              </el-popconfirm>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-dialog
        :close-on-click-modal="false"
        :visible.sync="addNodeDialogVisible"
        append-to-body
        title="新增节点"
        width="500px"
      >
        <approve-node-form ref="addNodeForm" v-bind="$attrs" :form="addNodeForm" :node-list="nodeList">
        </approve-node-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="handleAddNode">保存</el-button>
          <el-button @click="addNodeDialogVisible = false">取消</el-button>
        </div>
      </el-dialog>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="handleAdd">新增节点</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { getNode, addApproveNode, editApproveNode, deleteApproveNode } from '@/api/approve/approve'
  import ApproveNodeForm from '@/views/system/approve/approveNodeForm'

  export default {
    name: 'ApproveNodesDialog',
    components: {
      ApproveNodeForm,
    },
    computed: {
      isCurrentNodeTypeApprove() {
        return this.currentNode && this.currentNode.nodeType === 1
      },
      currentNodeType() {
        return this.dict.type.ApproveNodeType.find(dict => dict.value === String(this.currentNode.nodeType)).label
      },
    },

    dicts: ['ApproveNodeType'],

    data() {
      return {
        showNodeDetail: false,
        approveId: undefined,
        visible: false,
        radio: 'radio',
        currentNode: {},
        currentNodeRules: {
          nodeName: [
            {
              required: true,
              message: '节点名称不能为空！',
              trigger: 'blur',
            },
          ],
        },
        addNodeDialogVisible: false,
        addNodeForm: {
          nodeName: undefined,
          nodeType: 1,
          passOpe: 'Y',
        },
        nodeList: [],
      }
    },
    methods: {
      show(row) {
        this.approveId = row.id
        getNode(this.approveId).then(res => {
          this.nodeList = res.data
          this.visible = true
        })
      },
      nodeCssClass(nodeType) {
        return this.dict.type.ApproveNodeType.find(dict => dict.value === String(nodeType)).raw.cssClass
      },
      // 刷新节点信息
      refreshCurrentNode(item) {
        this.showNodeDetail = true
        this.currentNode = item
      },
      handleAdd() {
        this.addNodeDialogVisible = true
      },
      handleAddNode() {
        this.$refs.addNodeForm.validate(async valid => {
          if (!valid) {
            return
          }
          this.addNodeForm.approveId = this.approveId
          this.nodeList.splice(this.addNodeForm.nextNode, 0, this.addNodeForm)
          let nodeLevel = 0
          this.nodeList.forEach(node => {
            node.nodeLevel = nodeLevel
            nodeLevel = nodeLevel + 1
          })

          await addApproveNode(this.nodeList)
          this.addNodeDialogVisible = false
          this.$refs.addNodeForm.resetFields()
          getNode(this.approveId).then(res => {
            this.nodeList = res.data
          })
        })
      },
      // 修改节点
      handleEditNode() {
        this.$refs.currentNodeForm.validate(valid => {
          if (!valid) {
            return
          }
          editApproveNode(this.currentNode)
        })
      },
      handleCancel() {
        this.visible = false
        this.currentNode = {}
        this.showNodeDetail = false
      },
      // 删除节点
      handleDeleteNode() {
        deleteApproveNode(this.currentNode.id).then(res => {
          getNode(this.approveId).then(res => {
            this.nodeList = res.data
            this.currentNode = {}
            this.showNodeDetail = false
          })
        })
      },
    },
  }
</script>

<style scoped>
  .border-style {
    overflow: auto;
    border: #dcdfe6 solid 1px;
    height: 500px;
    border-radius: 4px;
  }

  /* 给字典预留的样式 */
  .nodes-button {
    background-color: #42adf9;
    margin: 20px auto;
    text-align: center;
    line-height: 50px;
    border-radius: 4px;
    width: 150px;
    height: 50px;
    cursor: pointer;
  }

  /* 给字典预留的样式 */
  .bg-begin {
    background-color: #ffa538;
  }

  /* 给字典预留的样式 */
  .bg-end {
    background-color: #38df68;
  }
</style>
