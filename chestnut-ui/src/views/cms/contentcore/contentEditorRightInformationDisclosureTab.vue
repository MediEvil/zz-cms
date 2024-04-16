<template>
  <div style="padding-left: 40px">
    <el-form-item label="政府信息公开" v-if="form.catalogInformationDisclosureFlag == 'Y'">
      <el-checkbox v-model="form.informationDisclosureFlag" true-label="Y" false-label="N" />
    </el-form-item>
    <template v-if="form.informationDisclosureFlag == 'Y'">
      <el-form-item label="组配分类" prop="disclosureGroupClassName">
        <el-input v-model="form.disclosureGroupClassName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('group')" />
        </el-input>
      </el-form-item>
      <el-form-item label="节点" prop="disclosureNodeName">
        <el-input v-model="form.disclosureNodeName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('node')" />
        </el-input>
      </el-form-item>
      <el-form-item label="主题分类" prop="disclosureThemeClassName">
        <el-input v-model="form.disclosureThemeClassName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('theme')" />
        </el-input>
      </el-form-item>
      <el-form-item label="服务对象">
        <el-input v-model="form.disclosureServerObjectName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('server')" />
        </el-input>
      </el-form-item>
      <el-form-item label="体裁分类" prop="disclosureGenreClassName">
        <el-input v-model="form.disclosureGenreClassName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('genre')" />
        </el-input>
      </el-form-item>
      <el-form-item label="发布机构">
        <el-input v-model="form.disclosurePublishAgencyName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('agency')" />
        </el-input>
      </el-form-item>
      <el-form-item
        label="五公开分类"
        prop="disclosureFivePublicName"
        v-if="form.catalogInformationDisclosureFivePublicFlag == 'Y'"
      >
        <el-input v-model="form.disclosureFivePublicName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('fivcPublic')" />
        </el-input>
      </el-form-item>
      <el-form-item
        label="项目公开分类"
        prop="disclosureProjectName"
        v-if="form.catalogInformationDisclosureProjectFlag == 'Y'"
      >
        <el-input v-model="form.disclosureProjectName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('project')" />
        </el-input>
      </el-form-item>
      <el-form-item
        label="有效性"
        prop="disclosureValidityName"
        v-if="form.catalogInformationDisclosureValidityFlag == 'Y'"
      >
        <el-input v-model="form.disclosureValidityName" placeholder="请选择" style="width: 80%">
          <el-button slot="append" icon="el-icon-document-checked" @click="openDialog('validity')" />
        </el-input>
      </el-form-item>

      <el-divider></el-divider>

      <el-form-item label="公开方式" prop="disclosureWayValue">
        <el-select v-model="form.disclosureWayValue" placeholder="请选择" style="width: 80%" @change="disclosureChange">
          <el-option v-for="dict in dict.type.disclosureWay" :key="dict.value" :label="dict.label" :value="dict.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="审核程序" prop="disclosureApproveSystemValue">
        <el-select
          v-model="form.disclosureApproveSystemValue"
          placeholder="请选择"
          style="width: 80%"
          @change="approveChange"
        >
          <el-option v-for="dict in dict.type.approveSystem" :key="dict.value" :label="dict.label" :value="dict.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="文件编号">
        <el-input v-model="form.disclosureFileCode" style="width: 80%"></el-input>
      </el-form-item>
      <el-form-item
        label="规范性文件登记号"
        prop="disclosurestandardFileCode"
        v-if="form.catalogInformationDisclosureStandardCodeFlag == 'Y'"
      >
        <el-input v-model="form.disclosurestandardFileCode" style="width: 80%"></el-input>
      </el-form-item>
      <el-form-item label="成文日期">
        <el-date-picker
          v-model="form.writtenDate"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="datetime"
          placeholder="选择日期"
          style="width: 80%"
        />
      </el-form-item>
      <el-form-item label="废止日期">
        <el-date-picker
          v-model="form.abolishDate"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="datetime"
          placeholder="选择日期"
          style="width: 80%"
        />
      </el-form-item>

      <template v-if="form.publicIndex">
        <el-divider></el-divider>
        <el-form-item label="顺序号">
          <el-input v-model="publicIndex" disabled style="width: 80%" />
        </el-form-item>
        <el-form-item label="索引号">
          <el-input v-model="form.publicIndex" disabled style="width: 80%" />
        </el-form-item>
      </template>
    </template>
    <!-- 信息公开tree选择 -->
    <catalog-disclosure-dialog ref="disclosureDialog" @ok="handleDisclosureDialogOk"></catalog-disclosure-dialog>
  </div>
</template>

<script>
  import catalogDisclosureDialog from '@/views/cms/contentcore/catalogDisclosureDialog'

  export default {
    name: 'contentEditorRightInformationDisclosureTab',
    components: {
      catalogDisclosureDialog,
    },
    dicts: ['disclosureWay', 'approveSystem'],
    props: {
      form: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {}
    },
    computed: {
      publicIndex() {
        let arr = this.form.publicIndex.split('-')
        return arr[arr.length - 1].toString().replace(/^0+/, '')
      },
    },
    methods: {
      openDialog(type) {
        this.$refs.disclosureDialog.open(type)
      },
      handleDisclosureDialogOk(data, type) {
        let id, name
        if (type == 'group') {
          this.$set(this.form, 'disclosureGroupClassId', data.id)
          this.$set(this.form, 'disclosureGroupClassName', data.label)
        }
        if (type == 'node') {
          this.$set(this.form, 'disclosureNodeId', data.id)
          this.$set(this.form, 'disclosureNodeName', data.label)
        }
        // 多选需要处理数据
        if (type == 'theme') {
          id = data.map(item => item.id)
          name = data.map(item => item.label)
          this.$set(this.form, 'disclosureThemeClassId', id.join(','))
          this.$set(this.form, 'disclosureThemeClassName', name.join(','))
        }
        if (type == 'server') {
          id = data.map(item => item.value)
          name = data.map(item => item.label)
          this.$set(this.form, 'disclosureServerObjectValue', id.join(','))
          this.$set(this.form, 'disclosureServerObjectName', name.join(','))
        }
        if (type == 'genre') {
          id = data.map(item => item.value)
          name = data.map(item => item.label)
          this.$set(this.form, 'disclosureGenreClassValue', id.join(','))
          this.$set(this.form, 'disclosureGenreClassName', name.join(','))
        }
        if (type == 'agency') {
          this.$set(this.form, 'disclosurePublishAgencyId', data.id)
          this.$set(this.form, 'disclosurePublishAgencyName', data.label)
        }
        if (type == 'fivcPublic') {
          console.log(data)
          id = data.map(item => item.value)
          name = data.map(item => item.label)
          this.$set(this.form, 'disclosureFivePublicValue', id.join(','))
          this.$set(this.form, 'disclosureFivePublicName', name.join(','))
        }
        if (type == 'project') {
          this.$set(this.form, 'disclosureProjectValue', '')
          this.$set(this.form, 'disclosureProjectName', '')
        }
        if (type == 'validity') {
          console.log(data.value)
          this.$set(this.form, 'disclosureValidityValue', data.value)
          this.$set(this.form, 'disclosureValidityName', data.label)
        }
      },
      disclosureChange(val) {
        this.dict.type.disclosureWay.forEach(item => {
          if (val == item.value) {
            this.$set(this.form, 'disclosureWayName', item.label)
          }
        })
      },
      approveChange(val) {
        this.dict.type.approveSystem.forEach(item => {
          if (val == item.value) {
            this.$set(this.form, 'disclosureApproveSystemName', item.label)
          }
        })
      },
    },
  }
</script>

<style scoped></style>
