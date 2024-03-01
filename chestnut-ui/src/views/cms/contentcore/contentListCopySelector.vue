<template>
  <div>
    <div class="share-flex">
      <div class="share-label">范围：</div>
      <el-select v-model="selectedSite" :popper-append-to-body="false" @change="handleChange">
        <el-option v-for="site in siteOptions" :key="site.siteId" :label="site.name" :value="site.siteId" />
      </el-select>
    </div>

    <div class="share-flex">
      <div class="share-label">
        方式
        <el-popover v-model="tipShow" placement="bottom" width="400">
          <p style="font-weight: 700">信息呈送</p>
          <p>信息链接：仅提取基本属性，不产生文章页，访问时跳转到源信息页面</p>
          <p>信息引用：源信息的副本与源信息存在引用关系，有文章页可单独访问</p>
          <p>信息实体：即信息复制</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="tipShow = false">关闭 </el-button>
          </div>
          <i slot="reference" class="el-icon-question" /> </el-popover
        >：
      </div>

      <!--      todo: 这些type相关的enum应当用dict从后端取-->
      <el-radio-group v-model="copyRadio">
        <el-radio :label="4">信息链接</el-radio>
        <el-radio :label="3">信息引用</el-radio>
        <el-radio :label="1">信息实体</el-radio>
      </el-radio-group>
      <div style="color: red; height: 100%; line-height: 28px">（链接在源信息发布成功后才会被呈送）</div>
    </div>
  </div>
</template>

<script>
  import { listSite } from '@/api/contentcore/site'

  export default {
    name: 'contentListCopySelector',
    props: {
      copyType: {
        type: Number,
        required: true,
      },
    },
    data() {
      return {
        siteOptions: [],
        selectedSite: this.$cache.local.get('CurrentSite'),
        tipShow: false,
        copyRadio: this.copyType,
      }
    },
    watch: {
      copyRadio(newVal) {
        this.$emit('update:copy-type', newVal)
      },
    },
    created() {
      this.getSiteOptions()
    },
    methods: {
      getSiteOptions() {
        listSite().then(res => {
          this.siteOptions = res.data.rows
        })
      },
      handleChange(selected) {
        this.$emit('site-change', selected)
      },
    },
  }
</script>

<style lang="scss" scoped>
  .share-flex {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    height: 30px;

    .share-label {
      width: 60px;
      color: #6a6a6a;
    }
  }
</style>
