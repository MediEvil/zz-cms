<template>
  <el-checkbox v-model="model" v-bind="$attrs" v-on="$listeners" :false-label="falseLabel" :true-label="trueLabel">
  </el-checkbox>
</template>

<script>
  export default {
    name: 'YesOrNoCheckbox',

    props: {
      value: {
        type: String,
        default: 'N',
      },
      yesOrNo: {
        type: Array,
        required: true,
      },
    },

    computed: {
      model: {
        get() {
          return this.value
        },

        set(val) {
          console.log(val)
          this.$emit('input', val)
        },
      },

      trueLabel() {
        return this.yesOrNo.find(dict => dict.label === '是').value
      },

      falseLabel() {
        return this.yesOrNo.find(dict => dict.label === '否').value
      },
    },
  }
</script>

<style scoped></style>
