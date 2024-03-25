<template>
  <el-dialog
    title="不通过理由"
    :visible="open"
    width="500px"
    @close="open = false"
    append-to-body
    style="margin-top: 30vh"
  >
    <div style="width: 400px; margin: 0 auto; line-height: 28px">
      <div>
        <span class="reasonTitle">审核人</span><span class="reasonInfo">{{ dialogForm.approveBy }}</span>
      </div>
      <div>
        <span class="reasonTitle">时间</span><span class="reasonInfo">{{ dialogForm.approveTime }}</span>
      </div>
      <div>
        <span class="reasonTitle">理由</span><span class="reasonInfo">{{ dialogForm.approveRejectRemark }}</span>
      </div>
    </div>
    <div slot="footer" class="dialog-footer">
      <el-button @click="open = false">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  export default {
    name: 'contentNoPassDialog',
    data() {
      return {
        open: false,
        dialogForm: {},
      }
    },
    methods: {
      show(row) {
        this.open = true
        this.dialogForm = row
      },
    },
  }
</script>

<style scoped>
  .reasonTitle {
    display: inline-block;
    width: 45%;
    text-align: right;
    margin-right: 10px;
    padding-right: 20px;
    line-height: 40px;
  }
  .reasonInfo {
    display: inline-block;
    line-height: 40px;
    width: calc(55% - 10px);
  }
</style>
