<template>
  <el-row>
    <el-col class="pr10">
      <el-card shadow="always" class="card-title">
        <div class="art-title bg-purple-white">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" maxlength="360" show-word-limit style="width: calc(100% - 250px)">
            </el-input>
            <el-popover placement="bottom" width="200" trigger="click" style="margin-left: 10px">
              <div>
                <el-row><el-checkbox v-model="blod">加粗</el-checkbox></el-row>
                <el-row><el-checkbox v-model="italic">斜体</el-checkbox></el-row>
                <el-row><el-checkbox v-model="underline">下划线</el-checkbox></el-row>
                <el-row>
                  <el-select v-model="fontSize" placeholder="请选择字号" style="width: 95%">
                    <el-option
                      v-for="item in fontSizeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    >
                    </el-option>
                  </el-select>
                </el-row>
                <el-row>
                  <div>
                    <div style="float: left; margin-top: 10px">颜色:</div>
                    <div style="float: left; margin-top: 5px">
                      <el-color-picker v-model="fontColor" color-format="hex" size="mini"></el-color-picker>
                    </div>
                  </div>
                </el-row>
              </div>
              <el-button slot="reference" size="small">
                <img src="../../../assets/images/editTitle.png" style="width: 14px; height: 12px" alt=""
              /></el-button>
            </el-popover>
            <el-button @click="checkRepeatTitle" style="margin-left: 10px">检查重复</el-button>
            <el-button :icon="icon" type="primary" style="margin-left: 10px" @click="showOtherTitle"></el-button>
          </el-form-item>

          <div v-if="showTitle" class="art-title bg-purple-white title-detial">
            <el-form-item label="副标题" prop="sub_title">
              <el-input v-model="form.sub_title" maxlength="120" show-word-limit class="content-editor-width" />
            </el-form-item>
            <el-form-item label="引题" prop="quoteTitle">
              <el-input v-model="form.quoteTitle" maxlength="120" show-word-limit class="content-editor-width" />
            </el-form-item>
            <el-form-item label="链接标题" prop="linkTitle">
              <el-input v-model="form.linkTitle" maxlength="120" show-word-limit class="content-editor-width" />
            </el-form-item>
            <el-form-item label="链接网址" prop="redirect_url">
              <el-input v-model="form.redirect_url" maxlength="120" show-word-limit class="content-editor-width" />
            </el-form-item>
          </div>

          <!-- <el-form-item :label="$t('CMS.Content.LinkFlag')" prop="linkFlag">
                    <el-checkbox v-model="form.linkFlag" true-label="Y" false-label="N"></el-checkbox>
                  </el-form-item>
                  <el-form-item :label="$t('CMS.Content.RedirectUrl')" v-if="form.linkFlag === 'Y'" prop="redirectUrl">
                    <el-input v-model="form.redirectUrl" placeholder="http(s)://" class="mb12" />
                    <el-dropdown @command="handleLinkTo">
                      <el-button type="primary">
                        {{ $t('CMS.ContentCore.InternalUrl') }}<i class="el-icon-arrow-down el-icon&#45;&#45;right"></i>
                      </el-button>
                      <el-dropdown-menu slot="dropdown">
                        <el-dropdown-item command="content">{{ $t('CMS.ContentCore.SelectContent') }}</el-dropdown-item>
                        <el-dropdown-item command="catalog">{{ $t('CMS.ContentCore.SelectCatalog') }}</el-dropdown-item>
                      </el-dropdown-menu>
                    </el-dropdown>
                  </el-form-item> -->
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script>
  export default {
    name: 'contentEditorTitle',
    props: {
      form: {
        type: Object,
        default: () => {},
      },
    },
    data() {
      return {
        // 标题样式
        blod: false,
        italic: false,
        underline: false,
        fontColor: '',
        fontSize: '',
        showTitle: false,
        fontSizeOptions: [
          {
            value: '10',
            label: '10px',
          },
          {
            value: '11',
            label: '11px',
          },
          {
            value: '12',
            label: '12px',
          },
          {
            value: '14',
            label: '14px',
          },
          {
            value: '16',
            label: '16px',
          },
          {
            value: '18',
            label: '18px',
          },
          {
            value: '20',
            label: '20px',
          },
          {
            value: '24',
            label: '24px',
          },
          {
            value: '36',
            label: '36px',
          },
        ],
        icon: 'el-icon-arrow-down',
      }
    },
    watch: {
      'form.title'(title) {
        this.joinHtml(title)
      },
    },
    methods: {
      showOtherTitle() {
        this.icon = this.showTitle ? 'el-icon-arrow-down' : 'el-icon-arrow-up'
        this.showTitle = !this.showTitle
      },
      // 检查标题是否重复
      checkRepeatTitle() {
        checkRepeat(this.form).then(response => {
          if (response.msg !== 'SUCCESS') {
            this.$modal.msgWarning(response.msg)
          } else {
            this.$modal.msgSuccess('标题未重复。')
          }
        })
      },
      // 拼接标题样式
      joinHtml(title) {
        let titleHtml = '<span style="'
        if (this.blod) {
          titleHtml += 'font-weight: bold;'
        }
        if (this.italic) {
          titleHtml += 'font-style: italic;'
        }
        if (this.underline) {
          titleHtml += 'text-decoration: underline;'
        }
        if (this.fontSize) {
          titleHtml += 'font-size: ' + this.fontSize + ';'
        }
        if (this.fontColor) {
          titleHtml += 'color: ' + this.fontColor + ';'
        }
        this.form.titleHtml = titleHtml = titleHtml + '">' + title + '</span>'
      },
      handleLinkTo(type) {
        if (type === 'content') {
          this.openContentSelector = true
        } else if (type === 'catalog') {
          this.openCatalogSelector = true
          this.catalogSelectorFor = 'linkflag'
        }
      },
    },
  }
</script>

<style scoped>
  .title-detial {
    width: 100%;
    margin-left: -20px;
    padding-left: 20px;
  }

  .content-editor-width {
    width: 100%;
  }
</style>
