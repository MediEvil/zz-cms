<template>
  <el-dialog :visible.sync="visible" append-to-body title="裁剪" width="600px" @close="handleClose" :fullscreen="true">
    <div class="cropper-content">
      <div class="cropper-box">
        <div class="cropper">
          <vue-cropper
            ref="cropper"
            :img="option.img"
            :outputSize="option.outputSize"
            :outputType="option.outputType"
            :info="option.info"
            :canScale="option.canScale"
            :autoCrop="option.autoCrop"
            :autoCropWidth="option.autoCropWidth"
            :autoCropHeight="option.autoCropHeight"
            :fixed="option.fixed"
            :fixedNumber="option.fixedNumber"
            :full="option.full"
            :fixedBox="option.fixedBox"
            :canMove="option.canMove"
            :canMoveBox="option.canMoveBox"
            :original="option.original"
            :centerBox="option.centerBox"
            :height="option.height"
            :infoTrue="option.infoTrue"
            :enlarge="option.enlarge"
            :mode="option.mode"
          >
          </vue-cropper>
        </div>
        <!--底部操作工具按钮-->
        <div class="footer-btn">
          <div class="scope-btn">
            <input
              type="file"
              id="uploads"
              style="position: absolute; clip: rect(0 0 0 0)"
              accept="image/png, image/jpeg, image/gif, image/jpg"
              @change="selectImg($event)"
            />
            <el-button size="mini" plain icon="el-icon-zoom-in" @click="changeScale(1)">放大</el-button>
            <el-button size="mini" plain icon="el-icon-zoom-out" @click="changeScale(-1)">缩小</el-button>
            <el-button size="mini" type="success" @click="handleSave">保存 <i class="el-icon-upload"></i></el-button>
          </div>
        </div>
      </div>

      <el-dialog title="保存" :visible.sync="saveDialogShow" width="30%" append-to-body>
        <el-form :inline="false" :model="saveForm" label-width="100px" :rules="rules" ref="form">
          <el-form-item label="是否另存">
            <el-switch v-model="saveForm.state" active-text="是" inactive-text="否"> </el-switch>
          </el-form-item>
          <el-form-item label="图片名称" prop="name" v-if="saveForm.state">
            <el-input v-model="saveForm.name"> </el-input>
          </el-form-item>
        </el-form>
        <span slot="footer" class="dialog-footer">
          <el-button @click="saveDialogShow = false">取 消</el-button>
          <el-button type="primary" @click="uploadImg">确 定</el-button>
        </span>
      </el-dialog>
    </div>
  </el-dialog>
</template>

<script>
  import { addFile, editListFile } from '@/api/contentcore/resourceClass'
  import { VueCropper } from 'vue-cropper'
  export default {
    name: 'resourceCropping',
    components: {
      VueCropper,
    },
    props: {
      open: {
        type: Boolean,
        default: false,
      },
      croppingImage: {
        type: String,
      },
      suffix: {
        type: String,
      },
      editId: {
        type: String,
      },
    },
    data() {
      return {
        visible: false,
        saveDialogShow: false,
        option: {
          img: '', //裁剪图片的地址
          outputSize: 1, //裁剪生成图片的质量(可选0.1 - 1)
          outputType: 'jpeg', //裁剪生成图片的格式（jpeg || png || webp）
          info: true, //图片大小信息
          canScale: true, //图片是否允许滚轮缩放
          autoCrop: true, //是否默认生成截图框
          autoCropWidth: 230, //默认生成截图框宽度
          autoCropHeight: 150, //默认生成截图框高度
          fixed: false, //是否开启截图框宽高固定比例
          fixedNumber: [1.53, 1], //截图框的宽高比例
          full: false, //false按原比例裁切图片，不失真
          fixedBox: false, //固定截图框大小，不允许改变
          canMove: false, //上传图片是否可以移动
          canMoveBox: true, //截图框能否拖动
          original: false, //上传图片按照原始比例渲染
          centerBox: true, //截图框是否被限制在图片里面
          height: true, //是否按照设备的dpr 输出等比例图片
          infoTrue: false, //true为展示真实输出图片宽高，false展示看到的截图框宽高
          maxImgSize: 3000, //限制图片最大宽度和高度
          enlarge: 1, //图片根据截图框输出比例倍数
          mode: 'contain', //图片默认渲染方式
        },
        id: {
          resourceClassificationId: undefined,
          editId: undefined,
        },
        saveForm: {
          state: false,
          name: undefined,
        },
        fileType: undefined,
        rules: {
          name: [{ required: true, message: '必须输入图片名称', trigger: 'blur' }],
        },
      }
    },
    computed: {},
    watch: {
      '$store.getters.resourceData': {
        handler(newVal) {
          if (!newVal.isRoot) {
            this.id.resourceClassificationId = newVal.id
          }
        },
        immediate: true,
      },
      editId: {
        handler(newVal) {
          this.id.editId = newVal
        },
        immediate: true,
      },
      croppingImage: {
        handler(newVal) {
          this.option.img = newVal
        },
        immediate: true,
      },
      suffix() {
        this.option.outputType = this.suffix
      },
      open() {
        this.visible = this.open
      },
    },
    methods: {
      //图片缩放
      changeScale(num) {
        num = num || 1
        this.$refs.cropper.changeScale(num)
      },
      handleSave() {
        this.saveDialogShow = true
      },
      //上传图片
      uploadImg() {
        this.$refs['form'].validate(valid => {
          if (valid) {
            this.$refs.cropper.getCropBlob(data => {
              let file = new File([data], `file.${this.option.outputType}`, { type: this.option.outputType })
              let formData = new FormData()
              formData.append('file', file)
              if (this.saveForm.state) {
                formData.append('name', this.saveForm.name)
                formData.append('resourceClassificationId', this.id.resourceClassificationId)
                addFile(formData).then(res => {
                  this.msgSuccess(res.code)
                })
              } else {
                formData.append('resourceClassificationId', this.id.editId)
                editListFile(formData).then(res => {
                  this.msgSuccess(res.code)
                })
              }
            })
          }
        })
      },
      msgSuccess(code) {
        if (code == 200) {
          this.saveDialogShow = false
          this.option.img = ''
          this.saveForm.state = false
          this.saveForm.name = undefined
          this.$modal.msgSuccess(this.$t('Common.OpSuccess'))
          this.$emit('ok')
        }
      },
      handleClose() {
        this.visible = false
        this.saveForm.state = false
        this.saveForm.name = undefined
        this.$emit('update:open', false)
      },
    },
  }
</script>

<style scoped lang="scss">
  .cropper-content {
    display: flex;
    height: calc(100vh - 200px);

    .cropper-box {
      flex: 1;
      width: 100%;
      height: 100%;
      background: red;

      .cropper {
        width: auto;
        height: 100%;
      }
    }
  }

  .footer-btn {
    margin-top: 30px;
    display: flex;

    .scope-btn {
      display: flex;
      justify-content: space-between;
      padding-right: 10px;
    }

    .btn {
      outline: none;
      display: inline-block;
      line-height: 1;
      white-space: nowrap;
      cursor: pointer;
      text-align: center;
      -webkit-box-sizing: border-box;
      box-sizing: border-box;
      outline: 0;
      -webkit-transition: 0.1s;
      transition: 0.1s;
      font-weight: 500;
      padding: 8px 15px;
      font-size: 12px;
      border-radius: 3px;
      color: #fff;
      background-color: #409eff;
      border-color: #409eff;
      margin-right: 10px;
    }
  }
</style>
