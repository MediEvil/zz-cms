<template>
  <el-dialog
    :close-on-click-modal="false"
    :visible.sync="visible"
    append-to-body
    style="margin-top: 12vh"
    title="流程节点处理人"
    width="35%"
  >
    <el-tabs type="border-card">
      <el-tab-pane label="用户">
        <div>
          <el-form
            :model="queryParams"
            ref="queryForm"
            size="small"
            class="el-form-search"
            style="text-align: left"
            :inline="true"
            label-width="60px"
          >
            <div class="mb12">
              <el-form-item prop="title" label="用户名">
                <el-input
                  v-model="queryParams.userName"
                  placeholder="请输入用户名"
                  clearable
                  style="width: 200px"
                  @keyup.enter.native="getUserList"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="mini" icon="el-icon-search" @click="getUserList">检索</el-button>
              </el-form-item>
            </div>
          </el-form>
          <el-table
            ref="userTable"
            :row-key="getRowKeys"
            :data="userList"
            height="330"
            style="width: 100%"
            @selection-change="selectUser"
          >
            <el-table-column :reserve-selection="true" type="selection" width="50" align="center" />
            <el-table-column label="用户编号" prop="objectId"></el-table-column>
            <el-table-column label="用户姓名" prop="objectName"></el-table-column>
          </el-table>
          <pagination
            v-show="userTotal > 0"
            :total="userTotal"
            :page.sync="queryParams.pageNum"
            :limit.sync="queryParams.pageSize"
            @pagination="getUserList"
            :auto-scroll="false"
            layout="total, prev, pager, next"
          />
        </div>
      </el-tab-pane>
      <el-tab-pane label="角色">
        <div>
          <el-form
            :model="queryParams"
            ref="queryForm"
            size="small"
            class="el-form-search"
            style="text-align: left"
            :inline="true"
            label-width="60px"
          >
            <div class="mb12">
              <el-form-item prop="title" label="角色名">
                <el-input
                  v-model="queryParams.roleName"
                  placeholder="请输入角色名"
                  clearable
                  style="width: 200px"
                  @keyup.enter.native="getRoleList"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="mini" icon="el-icon-search" @click="getRoleList">检索</el-button>
              </el-form-item>
            </div>
          </el-form>
          <el-table
            ref="roleTable"
            :row-key="getRowKeys"
            :data="roleList"
            height="364"
            style="width: 100%"
            @selection-change="selectRole"
          >
            <el-table-column :reserve-selection="true" type="selection" width="50" align="center" />
            <el-table-column label="角色" prop="objectName"></el-table-column>
          </el-table>
          <pagination
            v-show="roleTotal > 0"
            :total="roleTotal"
            :page.sync="queryParams.pageNum"
            :limit.sync="queryParams.pageSize"
            @pagination="getRoleList"
            :auto-scroll="false"
            layout="total, prev, pager, next"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handleSave">保存</el-button>
      <el-button @click="handleCancel">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { listUser, listRole } from '@/api/approve/approve'
  export default {
    name: 'catalogInfoApproveNodeOperatorSelectDialog',
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      index: {
        type: Number,
        default: 0,
      },
      objectList: {
        type: Array,
        default: () => [],
      },
    },
    data() {
      return {
        userTotal: 0,
        roleTotal: 0,
        queryParams: {
          pageNum: 1,
          pageSize: 7,
        },
        visible: this.open,
        userList: [],
        roleList: [],
        userAll: [],
        roleAll: [],
        resultUserList: [],
        resultRoleList: [],
      }
    },
    watch: {
      open() {
        this.visible = this.open
      },
      visible(newVal) {
        if (!newVal) {
          this.handleCancel()
        } else {
          // 回显上一次选择的节点操作人
          this.$nextTick(function () {
            this.recordOperator(this.roleAll, 'roleTable')
            this.recordOperator(this.userAll, 'userTable')
            this.getUserList()
            this.getRoleList()
          })
        }
      },
    },
    mounted() {
      this.getUserList()
      this.getRoleList()
      this.getUserAll()
      this.getRoleAll()
    },
    methods: {
      getUserAll() {
        listUser().then(res => {
          this.userAll = res.data.rows
        })
      },
      getRoleAll() {
        listRole().then(res => {
          this.roleAll = res.data.rows
        })
      },
      // 记录上一次节点操作人
      recordOperator(list, refsName) {
        const indexList = list
          .map((value, index) => {
            if (this.objectList.some(item => item.objectId == value.objectId && item.objectType == value.objectType))
              return index // 返回索引值
          })
          .filter(index => typeof index !== 'undefined')
        const rows = []
        indexList.forEach(i => {
          rows.push(list[i])
        })
        this.toggleSelection(rows, refsName)
      },
      // 回显选框
      toggleSelection(rows, refsName) {
        this.$refs[refsName].clearSelection()
        rows.forEach(row => {
          this.$refs[refsName].toggleRowSelection(row)
        })
      },
      getRowKeys(row) {
        return row.objectId //注意：如果记录唯一值为id，则用row.id.总之要返回记录的唯一标识
      },
      getUserList() {
        listUser(this.queryParams).then(res => {
          this.userList = res.data.rows
          this.userTotal = parseInt(res.data.total)
        })
      },
      getRoleList() {
        listRole(this.queryParams).then(res => {
          this.roleList = res.data.rows
          this.roleTotal = parseInt(res.data.total)
        })
      },
      // 取消按钮
      handleCancel() {
        this.$emit('close')
      },
      // 保存
      handleSave() {
        const arr = []
        this.resultUserList.concat(this.resultRoleList).forEach(item => {
          arr.push(item.objectName)
        })
        this.$emit('ok', arr.join(','), this.index, this.resultUserList.concat(this.resultRoleList))
      },
      // 选择用户
      selectUser(selection) {
        this.resultUserList = selection
      },
      // 选择角色
      selectRole(selection) {
        this.resultRoleList = selection
      },
    },
  }
</script>

<style scoped></style>
