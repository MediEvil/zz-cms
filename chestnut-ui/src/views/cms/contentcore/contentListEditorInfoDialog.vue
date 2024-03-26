<template>
  <el-dialog
    title="录入人"
    :visible="editorInfoDialogVisible"
    width="700px"
    :close-on-click-modal="false"
    append-to-body
    @close="close"
  >
    <div class="editor-info-container">
      <div v-for="(name, key) in listType" :key="key" class="editor-list">
        <div class="list-name">{{ name }}</div>
        <div class="list-info">{{ editorInfoList[key] }}</div>
      </div>
    </div>
    <div slot="footer" style="text-align: right">
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>
<script>
  import { getInfoByName } from '@/api/contentcore/content'
  export default {
    name: 'contentListEditorInfoDialog',
    props: {
      catalogId: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    data() {
      return {
        editorInfoDialogVisible: false,
        listType: {
          nickName: '姓名',
          userName: '登录名',
          organization: '机构',
          job: '职务',
          tel: '电话',
          fax: '传真',
          phone: '手机',
          email: '电子邮箱',
          qq: 'QQ',
          idCard: '身份证',
        },
        editorInfoList: [],
      }
    },
    methods: {
      open(row) {
        getInfoByName({
          userName: row.editor,
        })
          .then(res => {
            this.editorInfoList = {
              userName: res.data.user.userName,
              nickName: res.data.user.nickName,
              organization: res.data.user.organization,
              job: res.data.posts[0].postName,
              tel: res.data.user.tel,
              fax: res.data.user.fax,
              phone: res.data.user.phoneNumber,
              email: res.data.user.email,
              qq: res.data.user.qqNumebr,
              idCard: res.data.user.idCard,
            }
            this.editorInfoDialogVisible = true
          })
          .catch(() => {
            this.$message.error({
              message: '未查询到录入人的信息',
            })
          })
      },
      close() {
        this.editorInfoDialogVisible = false
      },
    },
  }
</script>
<style lang="scss">
  .editor-info-container {
    width: 100%;
    padding: 0 20px;
    padding-left: 0;
    display: flex;
    flex-wrap: wrap;
    box-sizing: border-box;

    .editor-list {
      width: 46%;
      display: flex;
      align-items: center;
      padding: 12px 0;
      height: 40px;
      margin-left: 20px;
      margin-bottom: 20px;

      .list-name {
        padding: 16px 0;
        width: 60px;
        text-align: right;
        color: #000;
      }

      .list-info {
        flex: 1;
        margin-left: 16px;
        padding: 16px 0;
        border-bottom: 1px solid #ccc;
      }
    }
  }
</style>
