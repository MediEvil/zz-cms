<template>
  <el-dialog
    title="信息合并"
    :visible="mergeDialogVisible"
    width="600px"
    :close-on-click-modal="false"
    append-to-body
    @close="close"
  >
    <el-form :model="mergeForm" ref="mergeForm" label-width="140px">
      <el-form-item label="按创建时间排序">
        <el-radio-group v-model="mergeForm.sort">
          <el-radio :label="0">降序</el-radio>
          <el-radio :label="1">升序</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="原信息是否删除">
        <el-radio-group v-model="mergeForm.delete">
          <el-radio :label="0">否</el-radio>
          <el-radio :label="1">是</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="信息间隔">
        <el-input v-model="mergeForm.interval" style="width: 120px"></el-input>行(为空或0则不加)
      </el-form-item>
    </el-form>

    <div slot="footer" style="text-align: right">
      <el-button type="primary" @click="handleOk">确定</el-button>
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { mergeContentEditor } from '@/api/contentcore/content'

  export default {
    name: 'contentListMergeDialog',
    props: {
      catalogId: {
        type: String,
        default: undefined,
        required: false,
      },
      selectedContents: {
        type: Array,
        default: [],
        required: false,
      },
    },
    data() {
      return {
        mergeDialogVisible: false,
        mergeForm: {
          sort: 0,
          delete: 0,
          interval: 0,
          catalogId: undefined,
          contentIds: [],
        },
      }
    },
    methods: {
      open() {
        this.mergeDialogVisible = true
      },
      close() {
        this.mergeDialogVisible = false
        this.mergeForm = {
          sort: 0,
          delete: 0,
          interval: 0,
          catalogId: undefined,
          contentIds: [],
        }
      },
      handleOk() {
        this.mergeForm.contentIds = this.selectedContents.map(row => row.contentId)
        this.mergeForm.catalogId = this.catalogId
        mergeContentEditor(this.mergeForm).then(res => {
          if (res.code == 200) {
            this.mergeForm = {
              sort: 1,
              delete: 1,
              interval: 0,
              catalogId: undefined,
              contentIds: [],
            }
            this.mergeDialogVisible = false
            this.$emit('ok', res.data)
          }
        })
      },
    },
  }
</script>

<style lang="scss"></style>
