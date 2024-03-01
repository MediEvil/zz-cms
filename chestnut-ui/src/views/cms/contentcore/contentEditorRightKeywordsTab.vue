<template>
  <div>
    <!-- <el-form-item :label="$t('CMS.Content.Catalog')" prop="catalogId">
      <el-button-group>
        <el-button plain type="primary" style="width:152px;" disabled>{{ form.catalogName }}</el-button>
        <el-button type="primary" icon="el-icon-edit" @click="handleCatalogChange"></el-button>
      </el-button-group>
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.Logo')" prop="logo">
      <cms-logo-view v-model="form.logo" :src="form.logoSrc" :width="210" :height="150"></cms-logo-view>
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.Author')" prop="author">
      <el-input v-model="form.author" />
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.Editor')" prop="editor">
      <el-input v-model="form.editor" />
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.Original')" prop="original">
      <el-switch v-model="form.original" active-value="Y" inactive-value="N"></el-switch>
    </el-form-item>
    <el-form-item label="属性" prop="attributes">
      <el-checkbox-group v-model="form.attributes">
        <el-checkbox v-for="dict in dict.type.CMSContentAttribute" :label="dict.value" :key="dict.value">{{
          dict.label }}</el-checkbox>
      </el-checkbox-group>
      <el-button>智能提取关键词及摘要</el-button>
    </el-form-item>
    <el-form-item label="关键词" prop="keywords">
      <cms-tag-editor v-model="form.keywords"></cms-tag-editor>
    </el-form-item> -->
    <div class="mb12" style="padding-left: 100px">
      <el-checkbox v-model="keywordButton" :disabled="true">关键词自动相关</el-checkbox>
      <el-button class="ml20" :disabled="true">智能提取关键词及摘要</el-button>
    </div>
    <el-form-item label="关键词">
      <el-input v-model="form.keyword" placeholder="输入或选择关键词">
        <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('keyword')"> </el-button>
      </el-input>
    </el-form-item>
    <el-form-item label="摘要">
      <el-input type="textarea" v-model="form.abstract" maxlength="500" :rows="10" show-word-limit />
    </el-form-item>
    <el-form-item label="备注">
      <el-input type="textarea" v-model="form.remark" maxlength="80" :rows="8" show-word-limit />
      <span style="color: red">备注信息请控制在80个字以内</span>
    </el-form-item>
    <!-- <el-form-item :label="$t('CMS.Content.Tags')" prop="tags">
      <cms-tag-editor v-model="form.tags" :select="true"></cms-tag-editor>
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.Source')" prop="source">
      <el-input v-model="form.source" />
    </el-form-item>
    <el-form-item :label="$t('CMS.Content.SourceUrl')" prop="sourceUrl">
      <el-input v-model="form.sourceUrl" placeholder="http(s)://" />
    </el-form-item>
    <el-divider></el-divider>

    <el-form-item :label="$t('CMS.Content.StaticPath')">
      <el-input v-model="form.staticPath" />
    </el-form-item>
    <el-form-item v-show="showTemplate" v-for="pp in publishPipeProps" :label="pp.pipeName" :key="pp.pipeCode"
      :prop="'template_' + pp.value">
      <el-input v-model="pp.props.template">
        <el-button slot="append" icon="el-icon-folder-opened" @click="handleSelectTemplate(pp)"></el-button>
      </el-input>
    </el-form-item>
    <el-divider></el-divider>
    <el-form-item label="公开索引号" prop="publicIndex" v-if="form.informationDisclosureFlag !== 'N'">
      <el-input v-model="form.publicIndex" :disabled="true" />
    </el-form-item> -->

    <!-- 关键字的dialog -->
    <keyword-dialog
      :open.sync="keywordDialogVisible"
      @ok="handleKeywordOk"
      @close="handleKeywordClose"
    ></keyword-dialog>
  </div>
</template>

<script>
  import keywordDialog from '@/views/cms/contentcore/keywordDialog'
  export default {
    name: 'contentEditorRightKeywordsTab',
    components: {
      keywordDialog,
    },
    props: {
      form: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {
        keywordButton: false,
        openCatalogSelector: false,
        keywordDialogVisible: false,
        catalogSelectorFor: '',
      }
    },
    methods: {
      handleCatalogChange() {
        this.openCatalogSelector = true
        this.catalogSelectorFor = 'change'
      },
      // 弹出层控制
      openDialog(type) {
        this.keywordDialogVisible = true
      },
      // 关键字选择完毕
      handleKeywordOk(selectedKeyword) {
        if (selectedKeyword.length > 0) {
          this.form.keywords = selectedKeyword[0].dictValue
        }
        this.keywordDialogVisible = false
      },
      // 关闭关键字弹窗
      handleKeywordClose() {
        this.keywordDialogVisible = false
      },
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
