<template>
  <div id="share-selector">
    <el-dialog
      :title="title"
      :visible.sync="visible"
      width="1000px"
      :close-on-click-modal="false"
      append-to-body
      class="share-selector"
      style="padding: 10px 20px"
    >
      <div class="share-flex">
        <div class="share-label">范围：</div>
        <el-select v-model="selected_site" placeholder="请选择" @change="handleChange" :popper-append-to-body="false">
          <el-option v-for="item in siteOptions" :key="item.value" :label="item.label" :value="item.value"> </el-option>
        </el-select>
      </div>

      <div class="share-flex">
        <div class="share-label">
          方式
          <el-popover placement="bottom" width="400" v-model="tipShow">
            <p style="font-weight: 700">信息呈送</p>
            <p>信息链接：仅提取基本属性，不产生文章页，访问时跳转到源信息页面</p>
            <p>信息引用：源信息的副本与源信息存在引用关系，有文章页可单独访问</p>
            <p>信息实体：即信息复制</p>
            <div style="text-align: right; margin: 0">
              <el-button size="mini" type="text" @click="tipShow = false">关闭</el-button>
            </div>
            <i slot="reference" class="el-icon-question"></i> </el-popover
          >：
        </div>
        <el-radio-group v-model="copyType">
          <el-radio :label="4">信息链接</el-radio>
          <el-radio :label="3">信息引用</el-radio>
          <el-radio :label="1">信息实体</el-radio>
        </el-radio-group>
        <div style="color: red; height: 100%; line-height: 28px">（链接在源信息发布成功后才会被呈送）</div>
      </div>

      <div class="tree-container tree-flex">
        <el-scrollbar style="height: 400px; flex: 1">
          <i class="el-icon-s-home" style="font-weight: bold; margin-bottom: 8px"> {{ siteName }}</i>
          <el-tree
            :data="catalogOptions"
            :props="defaultProps"
            :filter-node-method="filterNode"
            v-loading="loading"
            node-key="id"
            ref="tree"
            :expand-on-click-node="false"
            :highlight-current="true"
          >
            <template #default="{ node, data }">
              <button :disabled="node.disabled" class="tree-button" @click="handleNodeClick(data)">
                {{ node.label }}
              </button>
            </template>
          </el-tree>
        </el-scrollbar>

        <el-scrollbar style="height: 400px; width: 40%; margin-left: 20px; padding: 0 20px" v-if="this.type == 0">
          <ul v-if="selected_link.length > 0">
            <li class="type-title">链接呈送</li>
            <li v-for="(linkItem, index) in selected_link" :key="linkItem.id" class="seleced_list">
              {{ linkItem.label }}
              <i class="el-icon-close" style="font-weight: bold" @click="deleteSite(4, index, linkItem.id)"></i>
            </li>
          </ul>

          <ul v-if="selecte_cite.length > 0">
            <li class="type-title">引用呈送</li>
            <li v-for="(citeItem, index) in selecte_cite" :key="citeItem.id" class="seleced_list">
              {{ citeItem.label }}
              <i class="el-icon-close" style="font-weight: bold" @click="deleteSite(3, index, citeItem.id)"></i>
            </li>
          </ul>

          <ul v-if="selected_main.length > 0">
            <li class="type-title">实体呈送</li>
            <li v-for="(mainItem, index) in selected_main" :key="mainItem.id" class="seleced_list">
              {{ mainItem.label }}
              <i class="el-icon-close" style="font-weight: bold" @click="deleteSite(1, index, mainItem.id)"></i>
            </li>
          </ul>
        </el-scrollbar>

        <el-scrollbar v-else style="height: 400px; width: 70%; margin-left: 20px">
          <shareConetentList
            :contentListId="contentListId"
            :siteId="selected_site"
            @ok="handleOk"
            ref="shareConetentList"
          ></shareConetentList>
        </el-scrollbar>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="handleOk" v-if="type == 0">确定</el-button>
        <el-button @click="handleCancel">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
  import { submitShare, submitAccept } from '@/api/contentcore/content'
  import { getTreeData } from '@/api/contentcore/catalog'
  import { listSite } from '@/api/contentcore/site'
  import shareConetentList from '@/views/cms/contentcore/shareConetentList'

  export default {
    name: 'shareSelector',
    components: {
      shareConetentList,
    },
    props: {
      open: {
        type: Boolean,
        default: false,
        required: true,
      },
      type: {
        type: Number,
        default: 0,
        required: true,
      },
      shareIds: {
        type: Array,
        default: [],
        required: true,
      },
      cid: {
        type: String,
        default: undefined,
        required: false,
      },
    },
    data() {
      return {
        title: undefined,
        tipShow: false,
        loading: false,
        visible: this.open,
        // 栏目树数据
        catalogOptions: undefined,
        // 站点名称
        siteName: undefined,
        rootSelected: false,
        // 当前选中栏目ID
        defaultProps: {
          children: 'children',
          label: 'label',
        },
        copyType: 3,
        selected_site: '',
        siteOptions: [],
        selected_link: [],
        selecte_cite: [],
        selected_main: [],
        filter_array: [],
        contentListId: undefined,
      }
    },
    watch: {
      cid(newVal) {
        this.catalogId = newVal
      },
      open() {
        this.visible = this.open
      },
      visible(newVal) {
        if (newVal) {
          this.getSiteList()
        } else {
          this.handleCancel()
        }
      },
      type: {
        handler(newValue, oldVal) {
          if (newValue == 0) {
            this.title = '信息呈送'
          } else {
            this.title = '信息获取'
          }
        },
        immediate: true, // 第一次改变就执行
      },
    },
    methods: {
      getSiteList() {
        this.selected_link = []
        this.selecte_cite = []
        this.selected_main = []
        this.filter_array = []
        listSite().then(res => {
          this.siteOptions = []
          res.data.rows.map(item => {
            this.siteOptions.push({
              value: item.siteId,
              label: item.name,
            })
            if (item.siteId == this.$cache.local.get('CurrentSite')) {
              this.selected_site = item.siteId
            }
          })
          this.loadCatalogTreeData(this.$cache.local.get('CurrentSite'))
        })
      },

      loadCatalogTreeData(siteId) {
        this.rootSelected = false
        this.loading = true
        getTreeData({
          siteId: siteId,
          catalogId: this.catalogId,
          shareAndAcceptType: this.type == 0 ? 1 : 0,
        }).then(response => {
          if (response.code == 200) {
            this.catalogOptions = response.data.rows
            this.siteName = response.data.siteName
          }
          this.loading = false
        })
      },
      filterNode(value, data) {
        if (!value) return true
        return data.label.indexOf(value) > -1
      },
      // 添加选中栏目
      handleNodeClick(data) {
        if (this.type == 0) {
          this.filter_array.push({
            [this.selected_site]: data.id,
          })

          if (this.copyType == 4) {
            if (this.selected_link.length == 0) {
              this.selected_link.push(data)
            } else {
              let result = this.selected_link.some(item => {
                if (item.id == data.id) {
                  return true
                }
              })
              if (!result) {
                this.selected_link.push(data)
              }
            }
          }

          if (this.copyType == 3) {
            if (this.selecte_cite.length == 0) {
              this.selecte_cite.push(data)
            } else {
              let result = this.selecte_cite.some(item => {
                if (item.id == data.id) {
                  return true
                }
              })
              if (!result) {
                this.selecte_cite.push(data)
              }
            }
          }

          if (this.copyType == 1) {
            if (this.selected_main.length == 0) {
              this.selected_main.push(data)
            } else {
              let result = this.selected_main.some(item => {
                if (item.id == data.id) {
                  return true
                }
              })
              if (!result) {
                this.selected_main.push(data)
              }
            }
          }
        } else {
          this.contentListId = data.catalogId
        }
      },
      deleteSite(type, index, itemId) {
        for (let i = 0; i < this.filter_array.length; i++) {
          if (Object.values(this.filter_array[i])[0] == itemId) {
            this.filter_array.splice(i, 1)
            break
          }
        }
        if (type == 4) {
          this.selected_link.splice(index, 1)
        }
        if (type == 3) {
          this.selecte_cite.splice(index, 1)
        }
        if (type == 1) {
          this.selected_main.splice(index, 1)
        }
      },
      handleChange(selected) {
        this.loadCatalogTreeData(selected)
      },
      handleOk(contentIds) {
        if (this.type == 0) {
          let arr = []
          // 选中的站点集合
          this.filter_array.map(item => {
            arr.push(Object.keys(item)[0])
          })
          let params = {}
          params.catalogIdList = []
          params.sourceCatalogId = this.$store.getters.catalogId
          params.contentIds = this.shareIds
          // 过滤选中的站点
          params.targetSiteIds = [...new Set(arr)]
          if (this.selected_link.length > 0) {
            let ids = []
            this.selected_link.map(item => {
              ids.push(item.id)
            })
            params.catalogIdList.push({
              copyType: 4,
              catalogIds: ids,
            })
          }

          if (this.selecte_cite.length > 0) {
            let ids = []
            this.selecte_cite.map(item => {
              ids.push(item.id)
            })
            params.catalogIdList.push({
              copyType: 3,
              catalogIds: ids,
            })
          }

          if (this.selected_main.length > 0) {
            let ids = []
            this.selected_main.map(item => {
              ids.push(item.id)
            })
            params.catalogIdList.push({
              copyType: 1,
              catalogIds: ids,
            })
          }

          if (params.catalogIdList.length > 0) {
            submitShare(params).then(res => {
              this.$modal.msgSuccess(res.msg)
              this.$emit('ok')
            })
          } else {
            this.$modal.msgError('请选择需要呈送的栏目')
          }
        } else {
          let params = {}
          //最左侧的树状图ID
          params.catalogIdList = [
            {
              copyType: this.copyType,
              catalogIds: [this.$store.getters.catalogId],
            },
          ]
          //选中树状图栏目的ID
          params.sourceCatalogId = this.contentListId
          //子组件选中的文章内容ID数组
          params.contentIds = contentIds
          // 选中的目标站点
          params.targetSiteIds = [this.selected_site]
          submitAccept(params).then(res => {
            this.$modal.msgSuccess(res.msg)
            this.$emit('ok')
          })
        }
      },
      handleCancel() {
        //重置组件shareConetentList
        if (this.type == 1) {
          this.$refs.shareConetentList.reset()
        }
        this.$emit('close')
      },
    },
  }
</script>
<style lang="scss">
  // 下拉框显示不全解决方案
  .el-scrollbar {
    .el-scrollbar__wrap {
      padding-bottom: 12px !important;
    }
  }
</style>
<style scoped lang="scss">
  .tree-button {
    border: 0;
    background: 0;
    color: #606266;
  }

  .tree-button[disabled] {
    color: rgb(177, 171, 171) !important;
  }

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

  .tree-flex {
    width: 100%;
    height: 100%;
    display: flex;
  }

  .type-title {
    background: #eee;
    font-weight: 700;
    color: #000;
    padding: 2px 0;
  }

  .seleced_list {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-right: 20px;
    margin-bottom: 8px;
  }

  .share-selector .el-dialog__body {
    padding: 10px 20px;
  }

  .share-selector .header-toolbar {
    margin-bottom: 10px;
  }

  .share-selector .tree-container {
    margin: 10px 0;
  }

  .share-selector .tree-container .el-tree {
    height: 400px;
  }

  .share-selector .tree-container .el-scrollbar__wrap {
    overflow-x: hidden;
  }

  .share-selector .tree-container .tree-root {
    width: 100%;
    text-align: left;
  }

  .share-selector .tree-container .tree-root {
    width: 100%;
    text-align: left;
    border-radius: 0;
    padding: 5px;
  }

  .share-selector .tree-container .is-current {
    background-color: #edf6ff;
  }

  .share-selector .tree-container .tree-root:hover {
    background-color: #f5f7fa;
  }
</style>
