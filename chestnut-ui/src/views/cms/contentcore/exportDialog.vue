<template>
    <div class="exportDialog">
        <!-- 用户导出对话框 -->
        <el-form :model="exportForm" label-width="80px">
            <el-form-item label="文件格式">
                <el-radio-group v-model="exportForm.fileType">
                    <el-radio :label="1" :disabled="true">xml (支持xxgk) </el-radio>
                    <el-radio :label="2" :disabled="true">txt</el-radio>
                    <el-radio :label="3">excel (支持xxgk)</el-radio>
                    <el-radio :label="4" :disabled="true">word (支持xxgk)</el-radio>
                </el-radio-group>
            </el-form-item>
            <el-form-item label="信息范围" v-if="exportNumbers">
                <el-input-number v-model="exportForm.pageSizeBegin" controls-position="right" :min="1" :max="9999"
                    style="width: 110px;"></el-input-number>
                至
                <el-input-number v-model="exportForm.pageSizeEnd" controls-position="right" :min="2" :max="10000"
                    style="width: 110px;"></el-input-number>
                条
            </el-form-item>
        </el-form>
        <p style="color:red;padding:0 60px 0 12px;line-height: 30px;">注意:
            导出excel表格由于单元格有字符限制，故超过32003个字符先去除html标签，依然超出即截取内容
        </p>
        <div slot="footer" class="dialog-footer" style="text-align: right;">
            <el-button type="primary" @click="submitExport">导出</el-button>
            <el-button @click="close">关闭</el-button>
        </div>
    </div>
</template>

<script>
import { download } from "@/api/contentcore/content";
import { saveAs } from 'file-saver'
import { blobValidate } from "@/utils/chestnut";

export default {
    name: "exportDialog",
    props: {
        contentIds: {
            type: Array,
            default: [],
            required: false,
        },
        title: {
            type: String,
            default: '',
            required: false,
        },
    },
    data() {
        return {
            catalogId: this.$store.getters.catalogId,
            exportShow: false,
            exportForm: {
                fileType: 3,
                pageSizeBegin: 1,
                pageSizeEnd: 10,
            },
            exportNumbers: true
        };
    },
    watch: {
        contentIds: {
            handler(newVal) {
                console.log(newVal);
                if (newVal.length) {
                    this.exportNumbers = false
                } else {
                    this.exportNumbers = true
                }
            },
            immediate: true
        }
    },
    methods: {
        //提交导出
        submitExport() {
            let params = {
                contentIds: [],
                pageSizeBegin: this.exportForm.pageSizeBegin,
                pageSizeEnd: this.exportForm.pageSizeEnd,
                title: this.title,
                catalogId: this.catalogId
            }
            if (this.contentIds.length == 0) {
                params.contentIds = []
                this.downloadExport(params)
            } else {
                params.contentIds = this.contentIds.map(row => row.contentId)
                params.pageSizeBegin = 0
                params.pageSizeEnd = 0
                params.title = ''
                this.downloadExport(params)
            }
        },
        //下载excel处理
        downloadExport(params) {
            download(params).then(async (data) => {
                const isLogin = await blobValidate(data);
                if (isLogin) {
                    saveAs(new Blob([data]), `信息导出_${new Date().getTime()}.xlsx`)
                    this.$emit('close')
                } else {
                    const resText = await data.text();
                    const rspObj = JSON.parse(resText);
                    const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default']
                    Message.error(errMsg);
                }
            })
        },
        close() {
            this.$emit('close')
        },
    }
}
</script>