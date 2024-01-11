<template>
    <div class="importDialog">
        <!-- 用户导入对话框 -->
        <div style="padding:0 80px;">
            <div class="mb20">导入文件必须为UTF-8编码的信息文件(文件名后缀:.xml;.txt;”xls;”.xlsx)</div>
            <div style="display: flex;">
                <div class="mb20">导入信息样本:
                    <span @click="importTemplate"
                        style="color: blue;text-decoration: underline;cursor: pointer;">1.导入excel格式样本文件示例</span>
                </div>
                <!-- <div class="down-flex">
                    <p>1.导入XML格式样本文件示例</p>
                    <p>2.导入TXT格式样本文件示例</p>
                    <p>3.导入excel格式样本文件示例</p>
                </div> -->
            </div>
            <div class="mb20">导入文件大小限制在20MB以内</div>
            <div class="mb20">文件格式 (xml .txt xls .xlsx)</div>

            <el-upload ref="upload" class="mb20" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
                :action="upload.url + '?catalogId=' + catalogId" :disabled="upload.isUploading"
                :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
                <i class="el-icon-upload"></i>
                <div class="el-upload__text">{{ $t('System.User.ImportTip1') }}</div>
                <div class="el-upload__tip text-center" slot="tip">
                </div>
            </el-upload>

            <el-checkbox-group v-model="checkList" :disabled="true">
                <el-checkbox style="width: 130px;" class="mb20" :label="1">替换敏感词</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="2">立即发布</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="3">标题查重</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="4">匹配文件中录入人</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="5">关键词自动相关</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="6">过滤word</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="7">过滤hmi</el-checkbox>
                <el-checkbox style="width: 130px;" class="mb20" :label="8">替换附件下载路径</el-checkbox>
            </el-checkbox-group>

            <el-radio-group v-model="radio" class="mb20" :disabled="true">
                <el-radio style="width: 130px;" :label="1">导入后不做操作</el-radio>
                <el-radio style="width: 130px;" :label="2">导入后申请审核</el-radio>
                <el-radio style="width: 130px;" :label="3">导入后不审核</el-radio>
            </el-radio-group>

            <el-checkbox style="width: 130px;" :disabled="true" class="mb20" v-model="checkList2">导入排序</el-checkbox>
        </div>

        <div slot="footer" class="dialog-footer" style="text-align: right;">
            <el-button type="primary" @click="submitFileForm">{{ $t('Common.Submit') }}</el-button>
            <el-button @click="close">关闭</el-button>
        </div>
    </div>
</template>

<script>

import { getToken } from "@/utils/auth";

export default {
    name: "importDialog",
    props: {

    },
    data() {
        return {
            catalogId: this.$store.getters.catalogId,
            upload: {
                // 是否显示弹出层（用户导入）
                open: false,
                // 是否禁用上传
                isUploading: false,
                // 是否更新已经存在的用户数据
                updateSupport: 0,
                // 设置上传的请求头部
                headers: { Authorization: "Bearer " + getToken() },
                // 上传的地址
                url: process.env.VUE_APP_BASE_API + "/cms/content/importData"
            },
            radio: undefined,
            checkList: [],
            checkList2: true,
        };
    },
    watch: {

    },
    methods: {
        // 提交上传文件
        submitFileForm() {
            this.$refs.upload.submit();
        },
        // 文件上传中处理
        handleFileUploadProgress(event, file, fileList) {
            this.upload.isUploading = true;
        },
        // 文件上传成功处理
        handleFileSuccess(response, file, fileList) {
            this.upload.open = false;
            this.upload.isUploading = false;
            this.$refs.upload.clearFiles();
        },
        importTemplate() {
            this.download('cms/content/importTemplate', {
            }, `calalog_template_${new Date().getTime()}.xlsx`)
        },
        close() {
            this.$emit('close')
        },
    }
}
</script>