<template>
  <div>
    <!-- <el-divider content-position="left">{{ $t('CMS.Content.ExtendTemplate') }}</el-divider>
    <el-form-item v-for="pp in publishPipeProps" :label="pp.pipeName" :key="pp.pipeCode + '_ex'"
      :prop="'contentExTemplate_' + pp.value">
      <el-input v-model="pp.props.contentExTemplate">
        <el-button slot="append" icon="el-icon-folder-opened" @click="handleSelectTemplate(pp, true)"></el-button>
      </el-input>
    </el-form-item> -->
  </div>
</template>

<script>
  export default {
    name: 'contentEditorRightInformationDisclosureTab',
    props: {
      form: {
        type: Object,
        default: () => {},
      },
    },
    methods: {
      handleSelectTemplate(publishPipe, extend = false) {
        this.publishPipeActiveName = publishPipe.pipeCode
        this.selectExTemplate = extend
        this.$nextTick(() => {
          this.openTemplateSelector = true
        })
      },
    },
  }
</script>

<style scoped></style>
