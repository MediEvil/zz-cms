<template>
  <el-dialog title="信息删除" :visible.sync="open" width="600px" @close="close" append-to-body style="margin-top: 10vh">
    <div class="box-style">
      <el-form ref="form" :model="form" label-width="20px">
        <el-form-item>
          <span class="prompt-info-title" v-if="showInfo && catalogId > 0">
            您正在进行删除信息操作，其中已申请的信息将不会被删除，如果需要删除，请选择“强制删除已申请的信息”
          </span>
          <p class="prompt-info">您确认删除“{{ contentTitles }}”吗？</p>
        </el-form-item>
        <el-form-item prop="approveInfoFlag" v-if="showInfo && catalogId > 0">
          <el-switch
            v-model="form.approveInfoFlag"
            active-color="#13ce66"
            active-text="强制删除已申请的信息"
            active-value="0"
            inactive-value="1"
          >
          </el-switch>
        </el-form-item>
        <el-form-item prop="ope">
          <el-switch
            v-model="form.ope"
            active-color="#13ce66"
            active-text="放入回收站（若不选中该项，则信息将被彻底清除）"
            active-value="0"
            inactive-value="1"
          >
          </el-switch>
        </el-form-item>
      </el-form>
    </div>
    <div slot="footer" class="dialog-footer">
      <div>
        <el-button @click="submit" type="primary">确定</el-button>
        <el-button @click="close()">关闭</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script>
  import { deleteContent } from '@/api/contentcore/content'
  export default {
    name: 'contentDeleteDialog',
    components: {},
    data() {
      return {
        open: false,
        form: {
          ope: '0',
        },
        showInfo: false,
        contentTitles: '',
        catalogId: '',
      }
    },
    methods: {
      submit() {
        this.form.approveInfoFlag = this.form.approveInfoFlag ? this.form.approveInfoFlag : '1'
        deleteContent(this.form).then(res => {
          this.close()
          this.$parent.loadContentList()
        })
      },
      show(parmas) {
        this.open = true
        this.form.contentIds = parmas.contentIds
        this.contentTitles = parmas.contentTitles.join(',')
        this.showInfo = parmas.visible
        this.catalogId = parmas.catalogId
      },
      close() {
        this.open = false
        this.resetForm('form')
      },
    },
  }
</script>

<style scoped>
  .box-style {
    overflow: auto;
    height: 400px;
  }

  .prompt-info-title {
    font-size: 17px;
  }

  .prompt-info {
    font-size: 16px;
  }

  /deep/ .el-switch__label * {
    color: #606266;
    font-size: 16px;
  }
</style>
