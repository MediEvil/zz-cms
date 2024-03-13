<template>
  <el-dialog
    :title="title"
    :visible.sync="open"
    width="35%"
    append-to-body
    style="margin-top: 12vh"
    :close-on-click-modal="false"
  >
    <div class="left-box">
      <div class="left-top-box">待选操作人（单击选择）</div>
      <div>
        <div class="left-top-box">
          <span class="li-inner-box"><b>编号</b></span>
          <span class="li-inner-box"><b>用户名</b></span>
        </div>
        <ul v-for="item in userList">
          <li :id="item.userId" class="li-list" style="line-height: 20px; cursor: pointer" @click="selectUser(item)">
            <span class="li-inner-box">{{ item.userId }}</span>
            <span class="li-inner-box">{{ item.nickName }}</span>
          </li>
        </ul>
      </div>
    </div>
    <div class="selected-user right-box">
      <div class="right-top-box">已选操作人（双击删除）</div>
      <div class="right-middle-box">
        <ul v-for="item in resultUserList">
          <li
            :id="item.userId"
            class="li-list"
            style="line-height: 20px; cursor: pointer"
            @click="setSelectedUser(item)"
            @dblclick="removeElement(item)"
          >
            {{ item.nickName }}
          </li>
        </ul>
      </div>
      <div class="right-bottom-box">
        <span @click="removeSelectedElement()"><i class="el-icon-error"></i>删除选中</span>
        <span @click="removeAll()"><i class="el-icon-delete-solid"></i>清空全部</span>
      </div>
    </div>
    <div slot="footer" class="dialog-footer">
      <el-button @click="handleSave" type="primary">保存</el-button>
      <el-button @click="removeAll()" type="primary">清空</el-button>
      <el-button @click="handleCancel">取消</el-button>
    </div>
  </el-dialog>
</template>

<script>
  export default {
    name: 'nodeHandler',
    data() {
      return {
        open: false,
        title: '',
        userList: [],
        resultUserList: [],
        // 选中用户
        selectedUserArr: [],
      }
    },
    methods: {
      show(title, list) {
        this.open = true
        this.title = title
        this.userList = list
      },
      getList() {},
      // 取消按钮
      handleCancel() {
        this.resultUserList = []
        this.open = false
      },
      // 保存
      handleSave() {
        this.$emit('ok', this.resultUserList)
        this.resultUserList = []
        this.open = false
      },
      // 取消选中用户
      removeElement(element) {
        this.resultUserList = this.resultUserList.filter(item => item != element)
        this.userList.push(element)
      },
      // 选择用户
      selectUser(row) {
        this.userList = this.userList.filter(item => item != row)
        this.resultUserList.push(row)
      },
      // 清空全部用户
      removeAll() {
        this.userList = this.userList.concat(this.resultUserList)
        this.resultUserList = []
      },
      //删除选中的用户
      removeSelectedElement() {
        this.selectedUserArr.forEach(item => {
          document.getElementById(item.userId).classList.remove('selected-active')
        })
        this.resultUserList = this.resultUserList.filter(item => !this.selectedUserArr.includes(item))
        this.userList = this.userList.concat(this.selectedUserArr)
        this.selectedUserArr = []
      },
      // 设置选中的用户
      setSelectedUser(item) {
        const index = this.selectedUserArr.indexOf(item)
        if (index != -1) {
          document.getElementById(item.userId).classList.remove('selected-active')
          this.selectedUserArr.splice(index, 1)
        } else {
          this.selectedUserArr.push(item)
          document.getElementById(item.userId).classList.add('selected-active')
        }
      },
    },
  }
</script>

<style scoped>
  .selected-user {
    -moz-user-select: none;
    -webkit-user-select: none;
    -ms-user-select: none;
    user-select: none;
  }
  .selected-active {
    background-color: rgba(0, 122, 203, 0.55);
  }
  .left-box {
    height: 400px;
    width: 58%;
    border: rgba(0, 0, 0, 0.24) solid 1px;
    float: left;
  }
  .left-top-box {
    height: 34px;
    border-bottom: rgba(0, 0, 0, 0.24) solid 1px;
    line-height: 34px;
  }
  .right-box {
    height: 400px;
    width: 40%;
    border: rgba(0, 0, 0, 0.24) solid 1px;
    float: left;
    margin-left: 2%;
    margin-bottom: 50px;
  }
  .right-top-box {
    height: 34px;
    border-bottom: rgba(0, 0, 0, 0.24) solid 1px;
    line-height: 34px;
  }
  .right-middle-box {
    height: calc(100% - 68px);
  }
  .right-bottom-box {
    height: 34px;
    border-top: rgba(0, 0, 0, 0.24) solid 1px;
    line-height: 34px;
  }
  .li-inner-box {
    display: inline-block;
    width: 50%;
    padding-left: 5px;
  }
</style>
