<template>
  <el-dialog
    :title="title"
    :visible.sync="open"
    width="800px"
    @close="open = false"
    append-to-body
    style="margin-top: 10vh"
  >
    <el-form ref="form" :model="form" label-width="80px">
      <div v-if="!returnApplyBoxShow">
        <div v-if="form.processStatus === 2" class="reson-box">
          <span class="reson-title">申请人请求退回</span>
          <el-input type="textarea" v-model="form.remark" disabled></el-input>
        </div>
        <el-form-item label="意见" v-else>
          <el-input type="textarea" v-model="form.opinion"></el-input>
        </el-form-item>
        <el-form-item label="处理方式">
          <el-radio v-if="form.passOpe == 'Y'" v-model="form.approveOperate" :label="2">通过</el-radio>
          <el-radio v-if="form.sendBackOpe == 'Y'" v-model="form.approveOperate" :label="1">退回</el-radio>
          <el-radio v-if="form.terminateOpe == 'Y'" v-model="form.approveOperate" :label="3">终止</el-radio>
        </el-form-item>
        <el-form-item label="处理结果" v-if="form.approveOperate == 3">
          <el-radio v-model="form.terminateOperate" label="0">同意</el-radio>
          <el-radio v-model="form.terminateOperate" label="1">不同意</el-radio>
        </el-form-item>
        <el-form-item label="退回环节" v-if="form.approveOperate == 1">
          <el-select v-model="form.returnTo" placeholder="选择环节" style="width: 50%" @change="isShowOperatorSet">
            <el-option
              v-for="item in form.canReturnNodeList"
              :key="item.id"
              :label="item.nodeName"
              :value="item.nodeLevel"
            >
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item
          label="操作人"
          v-if="
            (form.approveOperate == 1 && isShowOperator) || (form.approveOperate == 2 && form.finalApproveFlag != 'Y')
          "
        >
          <el-input v-model="form.personNameArr" style="width: 70%">
            <el-button slot="append" @click="openNodeHandler()">选择 </el-button>
          </el-input>
        </el-form-item>
      </div>
      <div v-else>
        <el-form-item label="意见" prop="opinion" :rules="{ required: true, message: '意见不能为空', trigger: 'blur' }">
          <el-input type="textarea" v-model="form.opinion"></el-input>
        </el-form-item>
      </div>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <div style="text-align: center">
        <el-button v-if="!returnApplyBoxShow" @click="submit" type="primary">提交</el-button>
        <el-button v-if="returnApplyBoxShow" @click="reApprove" type="primary">重新申请</el-button>
        <el-button @click="open = false">返回</el-button>
      </div>
    </div>
    <!-- 节点处理人-->
    <node-handler ref="nodeHandler" @ok="saveNodeHandler"></node-handler>
  </el-dialog>
</template>

<script>
  import nodeHandler from '@/views/cms/contentcore/nodeHandler'
  import * as toDoApi from '@/api/toDo/toDo'

  export default {
    name: 'flowTrack',
    components: {
      nodeHandler,
    },
    data() {
      return {
        title: '',
        open: false,
        form: {
          approveOperate: 0,
          contentApproveId: '',
        },
        isShowOperator: false,
        returnApplyBoxShow: false, // 退回且当前节点为开始节点时为true
      }
    },
    methods: {
      submit() {
        if (this.form.approveOperate === 2 && !this.form.userIds && this.form.finalApproveFlag !== 'Y') {
          // 【通过】未选择操作人提示【确认通过该流程？】【操作人如果不选择，流程将提交给默认设置的处理人: nextNodeUser   确定继续？】
          this.$confirm('确认通过该流程？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          })
            .then(() => {
              this.$confirm('操作人如果不选择，流程将提交给默认设置的处理人:' + this.getNextNodeUsers(), '确定继续？', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
              })
                .then(() => {
                  this.doApproveNew()
                })
                .catch(() => {
                  this.$message.info('已取消操作')
                })
            })
            .catch(() => {
              this.$message.info('已取消操作')
            })
        } else if (this.form.approveOperate === 1 && this.form.returnTo == 0) {
          // 【退回】选择开始节点提示【流程将退回给申请人重新申请！确定继续？】
          this.$confirm('流程将退回给申请人重新申请！确定继续？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          }).then(() => {
            this.doApproveNew()
          })
        } else {
          this.$confirm('确认提交吗？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          }).then(() => {
            this.doApproveNew()
          })
        }
      },
      doApproveNew() {
        this.form.userIds = this.form.userIds ? this.form.userIds : []
        if (this.form.opinion) {
          this.form.remark = this.form.opinion
        }
        //  先调用父组件保存接口再提交
        this.$emit('handleSaveForChild', (flag, msg) => {
          if (flag) {
            toDoApi.doApproveNew(this.form).then(res => {
              this.$message.success('操作成功')
              this.close()
            })
          } else {
            this.$message.warning(msg)
          }
        })
      },
      openDialog() {
        this.open = true
      },
      show(contentApproveId, nodeLevel, processStatus) {
        if (nodeLevel === 0 && processStatus === 1) {
          this.form.contentApproveId = contentApproveId
          this.title = '重新申请'
          this.returnApplyBoxShow = true
          this.$parent.setJustUpdateVisible(true)
        } else {
          this.title = '流程处理'
          toDoApi.approveInfo(contentApproveId).then(res => {
            this.form = res.data
            // 设置仅修改按钮可见性
            this.$parent.setJustUpdateVisible(res.data.editFlag === 'Y' ? true : false)
            if (processStatus == 2) {
              this.form.approveOperate = 1
            }
            this.form.returnTo = this.form.canReturnNodeList[this.form.canReturnNodeList.length - 1].nodeLevel
          })
        }
      },
      close() {
        this.open = false
        this.isShowOperator = false
        this.returnApplyBoxShow = false
        this.$parent.handleGoBack()
      },
      openNodeHandler() {
        // 通过操作(approveOperate === 2)approveLevel+1 传给后端
        let approveLevel = 0
        if (this.form.approveOperate == 2) {
          approveLevel = this.form.approveLevel + 1
        } else {
          approveLevel = this.form.approveLevel
        }
        toDoApi.getNodeUser(this.form.contentApproveId, approveLevel).then(res => {
          this.$refs.nodeHandler.show('退回节点操作人', res.data)
        })
      },
      // 返回的操作人
      saveNodeHandler(list) {
        const arr = []
        const ids = []
        list.forEach(item => {
          arr.push(item.nickName)
          ids.push(item.userId)
        })
        this.$set(this.form, 'personNameArr', arr.join(','))
        this.form.userIds = ids
      },
      isShowOperatorSet(val) {
        // 开始节点不显示操作人
        if (val === this.form.canReturnNodeList[0].nodeLevel) {
          this.isShowOperator = false
        } else {
          this.isShowOperator = true
        }
      },
      // 获取下一节点默认处理人字符串
      getNextNodeUsers() {
        const nextNodeUserArr = []
        this.form.nextNodeUser.forEach(item => {
          nextNodeUserArr.push(item.nickName)
        })
        return nextNodeUserArr.join(',')
      },
      // 重新申请
      reApprove() {
        this.$refs['form'].validate(valid => {
          if (valid) {
            this.form.remark = this.form.opinion
            //  先调用父组件保存接口再提交
            this.$emit('handleSaveForChild', (flag, msg) => {
              if (flag) {
                toDoApi.reApprove(this.form).then(res => {
                  this.$message.success('申请成功')
                  this.close()
                })
              } else {
                this.$message.warning(msg)
              }
            })
          }
        })
      },
    },
  }
</script>

<style scoped>
  .reson-title {
    color: #aa1111;
    display: inline-block;
    margin-bottom: 5px;
  }
  .reson-box {
    margin-left: 10px;
    padding-bottom: 20px;
    border-bottom: rgba(166, 166, 166, 0.27) solid 1px;
    margin-bottom: 10px;
  }
</style>
