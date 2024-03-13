<template>
  <div>
    <div v-if="copyType === 3" class="cite">引</div>
    <div v-else-if="copyType === 4" class="link">链</div>
    <i v-else class="el-icon-document article"></i>
  </div>
</template>

<script>
  export default {
    name: 'showIconBycopyType',
    props: {
      copyType: {
        type: Number,
        default: 0,
      },
    },
  }
</script>

<style scoped>
  .cite {
    color: #fff;
    background: red;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }

  .link {
    color: #fff;
    background: #1890ff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
  }
  .article {
    color: #000;
    background: #fff;
    border-radius: 2px;
    width: 20px;
    height: 20px;
    line-height: 20px;
    font-size: 20px;
  }
</style>
