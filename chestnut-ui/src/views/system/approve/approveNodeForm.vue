<template>
  <el-form ref="form" v-bind="$attrs" :model="form" :rules="rules" class="el-form-dialog" label-width="100px">
    <el-card header="基本属性" class="box-card">
      <el-form-item label="节点名称" prop="nodeName">
        <el-input v-model="form.nodeName" :disabled="!isCurrentNodeTypeApprove" />
      </el-form-item>
      <el-form-item label="节点类型" prop="nodeType">
        <el-radio v-model="radio" label="radio">{{ currentNodeType }}</el-radio>
      </el-form-item>
    </el-card>

    <el-card v-if="isCurrentNodeTypeApprove" header="操作属性" class="box-card">
      <el-form-item label="操作方式">
        <yes-or-no-checkbox v-model="form.passOpe" v-bind="$attrs" disabled label="通过" />
        <yes-or-no-checkbox v-model="form.sendBackOpe" v-bind="$attrs" label="退回" />
        <yes-or-no-checkbox v-model="form.terminateOpe" v-bind="$attrs" label="终止" />
      </el-form-item>
    </el-card>

    <el-card v-if="!form.id">
      <el-form-item label="前置节点" prop="prevNode">
        <el-select
          v-model="form.prevNode"
          placeholder="请选择"
          value-key="value"
          @change="form.nextNode = form.prevNode + 1"
        >
          <el-option
            v-for="(item, index) in nodeList.slice(0, -1)"
            :key="item.id"
            :label="item.nodeName"
            :value="index"
          >
          </el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="后缀节点" prop="nextNode">
        <el-select v-model="form.nextNode" disabled placeholder="请选择" value-key="value">
          <el-option v-for="(item, index) in nodeList" :key="item.id" :label="item.nodeName" :value="index">
          </el-option>
        </el-select>
      </el-form-item>
    </el-card>
  </el-form>
</template>

<script>
  import YesOrNoCheckbox from '@/components/YesOrNoCheckbox'

  export default {
    name: 'approveNodeForm',

    components: {
      YesOrNoCheckbox,
    },

    computed: {
      currentNodeType() {
        return this.approveNodeTypeDict.find(dict => dict.value === String(this.form.nodeType))?.label
      },
    },
    props: {
      form: {
        type: Object,
        required: true,
      },
      isCurrentNodeTypeApprove: {
        type: Boolean,
        default: true,
      },
      nodeList: {
        type: Array,
        default: () => [],
      },
      approveNodeTypeDict: {
        type: Array,
        default: () => [
          {
            label: '开始节点',
            value: '0',
          },
          {
            label: '审核节点',
            value: '1',
          },
          {
            label: '结束节点',
            value: '2',
          },
        ],
      },
    },

    data() {
      return {
        radio: 'radio',
        rules: {
          nodeName: [{ required: true, message: '流程名称不能为空！', trigger: 'blur' }],
          nodeType: [{ required: true, message: '流程类型不能为空！', trigger: 'blur' }],
          prevNode: [{ required: true, message: '前置节点不能为空！', trigger: 'blur' }],
        },
      }
    },

    mounted() {
      this.extendMethod()
    },

    methods: {
      extendMethod() {
        const refMethod = Object.entries(this.$refs['form'])
        for (const [key, value] of refMethod) {
          if (!(key.includes('$') || key.includes('_'))) {
            this[key] = value
          }
        }
      },
      validate(callback) {
        this.$refs.form.validate(valid => {
          callback(valid)
        })
      },
    },
  }
</script>

<style scoped>
  .box-card {
    margin-bottom: 5px;
  }
</style>
