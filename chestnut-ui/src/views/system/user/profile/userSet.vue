<template>
    <div class="app-container">
        <el-form ref="form" :model="userSetData" label-width="240px">

            <div class="flex">
                <div>默认复制文本自动清除格式</div>
                <el-switch v-model="userSetData.copyTextAutoClearFlag" active-value="Y" inactive-value="N">
                </el-switch>
            </div>

            <div class="flex">
                <div>默认设置首张图片</div>
                <el-switch v-model="userSetData.firstImageFlag" active-value="Y" inactive-value="N">
                </el-switch>
            </div>

            <div class="flex">
                <div>默认图片插入换行</div>
                <el-switch v-model="userSetData.imageWrapFlag" active-value="Y" inactive-value="N">
                </el-switch>
            </div>

            <div class="flex">
                <div>默认信息来源自动填充<el-tooltip :content="tipText" placement="top">
                        <i class="el-icon-warning"></i>
                    </el-tooltip></div>
                <el-switch v-model="userSetData.sourceAutoFillFlag" active-value="Y" inactive-value="N">
                </el-switch>
            </div>

            <el-button type="primary" size="small" @click="handleSave">{{ $t('Common.Save') }}</el-button>
        </el-form>
    </div>
</template>
  
<script>
import { updateUserProfile } from "@/api/system/user";

export default {
    name: "userSet",
    props: {
        userSetData: {
            type: Object
        }
    },
    data() {
        return {
            labelPosition: 'left',
            tipText: '默认同一用户，同一栏目下，信息来源自动填充为该栏目上次信息的信息来源',
        };
    },
    methods: {
        handleSave() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    updateUserProfile(this.userSetData).then(response => {
                        this.$modal.msgSuccess(response.msg);
                    });
                }
            });
        }
    }
};
</script>

<style>
.flex {
    display: flex;
    width: 240px;
    font-size: 14px;
    font-weight: 700;
    color: #606266;
    margin: 20px 20px 20px 0;
    justify-content: space-between;
    align-items: center;
}
</style>
  