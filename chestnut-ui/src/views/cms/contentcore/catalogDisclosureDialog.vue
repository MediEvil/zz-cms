<template>
  <el-dialog
    id="disclosure-selector"
    :close-on-click-modal="false"
    :visible.sync="disclosureDialogVisible"
    append-to-body
    class="disclosure-selector"
    style="padding: 0px 20px"
    :title="title"
    width="450px"
    @close="close"
  >
    <div class="tree-flex">
      <el-scrollbar style="height: 400px">
        <el-tree
          ref="tree"
          v-loading="treeLoading"
          :props="defaultProps"
          :show-checkbox="multiple"
          :check-strictly="true"
          :data="catalogTree"
          :expand-on-click-node="false"
          highlight-current
          node-key="id"
          @node-click="handleNodeClick"
          @check="getCheckedNodes"
        >
        </el-tree>
      </el-scrollbar>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handleOk">确定 </el-button>
      <el-button @click="close">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
  import { getGroupTreeData, getNodeTreeData, getThemeTreeData, getAgencyTreeData } from '@/api/extend/disclosureTree'

  export default {
    name: 'catalogDisclosureDialog',
    dicts: ['serverObjectClass', 'genreClass', 'fiveInfoClass', 'projectPublicClass', 'Validity'],
    data() {
      return {
        title: undefined,
        disclosureDialogVisible: false,
        treeLoading: false,
        // 栏目树数据
        catalogTree: [],
        // 站点名称
        siteName: '',
        seletedTreeData: undefined,
        type: undefined,
        //  开启多选
        multiple: false,
        defaultProps: {
          children: 'children',
          label: 'label',
        },
      }
    },
    methods: {
      open(type) {
        // type 区分是哪一个类型，并且确定需要反传回去
        this.type = type
        this.disclosureDialogVisible = true
        this.treeLoading = true
        if (type == 'group') {
          this.title = '组配分类'
          getGroupTreeData().then(res => {
            this.handleResponse(res.data.rows)
          })
        }
        if (type == 'node') {
          this.title = '节点绑定'
          getNodeTreeData().then(res => {
            this.handleResponse(res.data.rows)
          })
        }
        if (type == 'theme') {
          this.title = '主题分类'
          this.multiple = true
          getThemeTreeData().then(res => {
            this.handleResponse(res.data.rows)
          })
        }
        if (type == 'server') {
          this.title = '服务对象'
          this.multiple = true
          this.handleResponse(this.dict.type.serverObjectClass)
        }
        if (type == 'genre') {
          this.title = '体裁分类'
          this.multiple = true
          this.handleResponse(this.dict.type.genreClass)
        }
        if (type == 'agency') {
          this.title = '发布机构'
          getAgencyTreeData().then(res => {
            this.handleResponse(res.data.rows)
          })
        }
        if (type == 'fivcPublic') {
          this.title = '五公开分类'
          this.multiple = true
          this.handleResponse(this.dict.type.fiveInfoClass)
        }
        if (type == 'project') {
          this.title = '项目公开分类'
          this.handleResponse(this.dict.type.projectPublicClass)
        }
        if (type == 'validity') {
          this.title = '有效性'
          this.handleResponse(this.dict.type.Validity)
        }
      },
      // 统一tree处理数据
      handleResponse(treeData) {
        this.catalogTree = treeData
        this.treeLoading = false
      },
      // 关闭弹框
      close() {
        this.disclosureDialogVisible = false
        this.multiple = false
      },
      // 单选的数据
      handleNodeClick(data) {
        this.seletedTreeData = data
      },
      // 多选的数据
      getCheckedNodes(data, group) {
        this.seletedTreeData = group.checkedNodes
      },
      handleOk() {
        this.close()
        this.$emit('ok', this.seletedTreeData, this.type)
      },
    },
  }
</script>

<style lang="scss" scoped>
  .tree-button {
    border: 0;
    background: 0;
    color: #606266;
  }

  .tree-button[disabled] {
    color: rgb(177, 171, 171) !important;
  }

  .disclosure-flex {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    height: 30px;

    .disclosure-label {
      width: 60px;
      color: #6a6a6a;
    }
  }

  .tree-flex {
    width: 100%;
    height: 100%;
  }

  .type-title {
    background: #eee;
    font-weight: 700;
    color: #000;
    padding: 2px 0;
  }

  .selected-list {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-right: 20px;
    margin-bottom: 8px;
  }

  .disclosure-selector .el-dialog__body {
    padding: 10px 20px;
  }

  .disclosure-selector .header-toolbar {
    margin-bottom: 10px;
  }

  .disclosure-selector .el-tree {
    height: 400px;
  }

  .disclosure-selector .el-scrollbar__wrap {
    overflow-x: hidden;
  }

  .disclosure-selector .tree-root {
    width: 100%;
    text-align: left;
  }

  .disclosure-selector .tree-root {
    width: 100%;
    text-align: left;
    border-radius: 0;
    padding: 5px;
  }

  .disclosure-selector .is-current {
    background-color: #edf6ff;
  }

  .disclosure-selector .tree-root:hover {
    background-color: #f5f7fa;
  }
</style>
