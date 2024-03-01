<template>
  <div class="bg-purple-white">
    <el-card shadow="always">
      <el-tabs v-model="activeName">
        <el-tab-pane label="作者附件" name="author">
          <span slot="label" class="tab-pane-icon"><img src="@/assets/images/edit.png" /></span>
          <attachment-page :form="form"></attachment-page>
        </el-tab-pane>

        <el-tab-pane label="关键词摘要" name="basic">
          <span slot="label" class="tab-pane-icon"><img src="@/assets/images/abstract.png" /></span>
          <keyword-page :form="form"></keyword-page>
        </el-tab-pane>

        <el-tab-pane label="日期时间" name="date">
          <span slot="label" class="tab-pane-icon"><img src="@/assets/images/date.png" /></span>
          <time-page :form="form" :onType="onType"></time-page>
        </el-tab-pane>

        <el-tab-pane label="扩展" name="extend">
          <span slot="label" class="tab-pane-icon"><img src="@/assets/images/extend.png" style="height: 40px" /></span>
          <information-page :form="form"></information-page>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>
<script>
  import contentEditorAttachmentTab from '@/views/cms/contentcore/contentEditorRightAttachmentTab'
  import contentEditorRightInformationDisclosureTab from '@/views/cms/contentcore/contentEditorRightInformationDisclosureTab'
  import contentEditorRightTimeTab from '@/views/cms/contentcore/contentEditorRightTimeTab'
  import contentEditorRightKeywordsTab from '@/views/cms/contentcore/contentEditorRightKeywordsTab'

  export default {
    name: 'contentEditorExtraTabs',
    components: {
      'attachment-page': contentEditorAttachmentTab,
      'keyword-page': contentEditorRightKeywordsTab,
      'time-page': contentEditorRightTimeTab,
      'information-page': contentEditorRightInformationDisclosureTab,
    },
    props: {
      form: {
        type: Object,
        default: () => {},
      },
      onType: {
        type: String,
        default: 'Add',
      },
    },
    data() {
      return {
        activeName: 'author',
      }
    },
    methods: {},
  }
</script>

<style scoped>
  .tab-pane-icon {
    display: inline-block;
    width: 100px;
    text-align: center;
  }
</style>
