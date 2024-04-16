<template>
  <div class="app-container stylesSetting" v-loading="loading">
    <codemirror
      class="template-editor"
      ref="cmEditor"
      v-model="form.contentLabelStyle"
      :options="cmOptions"
      @ready="handleCMReady"
      @input="handleCMChange"
    ></codemirror>
    <div style="margin-top: 20px">
      <el-button type="primary" @click="handleSave" v-hasPermi="['information:style:edit']">保存</el-button>
      <el-button type="default" @click="reset">清空</el-button>
    </div>
  </div>
</template>

<script>
  import { codemirror } from 'vue-codemirror'
  import 'codemirror/mode/javascript/javascript.js'
  import 'codemirror/lib/codemirror.css'
  import 'codemirror/keymap/sublime' //sublime编辑器效果
  import 'codemirror/theme/dracula.css' // 配置里面也需要theme设置为monokai
  import 'codemirror/addon/selection/active-line' //光标行背景高亮
  import 'codemirror/mode/vue/vue.js' // 配置里面也需要mode设置为vue
  // 搜索需要引入
  import 'codemirror/addon/scroll/annotatescrollbar.js'
  import 'codemirror/addon/search/matchesonscrollbar.js'
  import 'codemirror/addon/search/match-highlighter.js'
  import 'codemirror/addon/search/jump-to-line.js'
  import 'codemirror/addon/dialog/dialog.js'
  import 'codemirror/addon/dialog/dialog.css'
  import 'codemirror/addon/search/searchcursor.js'
  import 'codemirror/addon/search/search.js'

  import { getStyle, saveStyle } from '@/api/extend/styleSetting'

  export default {
    name: 'stylesSetting',
    components: { codemirror },
    data() {
      return {
        loading: false,
        cmOptions: {
          tabSize: 2, // tab的空格个数
          theme: 'dracula', //主题样式
          lineNumbers: true, //是否显示行数
          lineWrapping: true, //是否自动换行
          styleActiveLine: true, //line选择是是否加亮
          matchBrackets: true, //括号匹配
          mode: 'vue',
          keyMap: 'sublime', // 快捷键方案：sublime、emacs、vim
          readOnly: false, //只读
        },
        form: {},
        editor: undefined,
      }
    },
    mounted() {
      let that = this
      that.clientHeight = `${document.documentElement.clientHeight}` //获取浏览器可视区域高度
      // // 设置codemirror高度
      that.$refs['cmEditor'].codemirror.setSize('auto', this.clientHeight - 220)

      // 监听屏幕
      window.onresize = function () {
        that.clientHeight = `${document.documentElement.clientHeight}`
        // 设置代码区域高度
        if (that.$refs['cmEditor'] && that.$refs['cmEditor'].codemirror) {
          that.$refs['cmEditor'].codemirror.setSize('auto', parseFloat(that.clientHeight) - 220)
        }
      }
      this.loading = true
      getStyle().then(response => {
        this.form = response.data
        this.loading = false
      })
    },
    methods: {
      handleSave() {
        saveStyle(this.form).then(response => {
          this.$modal.msgSuccess(response.msg)
        })
      },
      reset() {
        this.form.contentLabelStyle = ''
      },
      handleCMReady() {},
      handleCMChange() {},
    },
  }
</script>

<style lang="scss">
  .stylesSetting {
    color: #6a6a6a;

    .CodeMirror {
      height: 100%;
    }
  }
</style>
