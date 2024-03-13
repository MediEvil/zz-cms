<template>
  <el-switch
    v-model="model"
    v-bind="$attrs"
    v-on="$listeners"
    :active-value="activeValue"
    :inactive-value="inactiveValue"
    active-color="#13ce66"
  />
</template>

<script>
  export default {
    name: 'EnableOrDisableSwitch',

    props: {
      value: {
        type: [String, Boolean],
        default: '',
      },
      enableOrDisable: {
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
          this.$emit('input', val)
        },
      },
      activeValue() {
        return this.enableOrDisable.find(dict => dict.label === '启用').value
      },
      inactiveValue() {
        return this.enableOrDisable.find(dict => dict.label === '禁用').value
      },
    },
  }
</script>

<style scoped></style>
