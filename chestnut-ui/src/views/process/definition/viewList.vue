<template>
    <div class="app-container" style="min-height: 400px;">
        <el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px" class="demo-dynamic">

            <el-row :gutter="20">
                <el-col :span="8">
                    <el-form-item label="流程名称" prop="approveName">
                        <el-input v-model="form.approveName" placeholder="流程名称" clearable size="small" />
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="流程类型" prop="type">
                        <el-select v-model="form.type" placeholder="请选择流程类型" style="width: 100%;">
                            <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value">
                            </el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <!-- <el-form-item v-for="(approveStepsDTO, index) in form.approveStepsDTOList" label="审批人" :key="index">
                        <el-input v-model="approveStepsDTO.objectName" placeholder="请选择审批人" 
                            size="small" />
                    </el-form-item> -->
                    <el-form-item label="审核层级" prop="approveLevel">
                        <el-select v-model="form.approveLevel" placeholder="请选择审核层级" style="width: 100%;" @change="change">
                            <el-option v-for="item in options2" :key="item.value" :label="item.label" :value="item.value">
                            </el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
            </el-row>

            <el-row :gutter="20" v-for="(approveStepsDTO, index) in   form.approveStepsDTOList  " :key="index">
                <el-col :span="8">
                    <el-form-item label="用户类型">
                        <el-select v-model="approveStepsDTO.objectType" placeholder="请选择用户类型" style="width: 100%;">
                            <el-option v-for="item in options3" :key="item.value" :label="item.label" :value="item.value">
                            </el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="审批人" :prop="'approveStepsDTOList.' + index + '.objectName'"
                        :rules="{ required: true, message: '流程名称不能为空', trigger: 'change' }" :key="index">
                        <el-input v-model="approveStepsDTO.objectName" placeholder="请选择审批人"
                            @focus="handleFocus(index, approveStepsDTO)" size="small" />
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="用户层级">
                        <el-input v-model="approveStepsDTO.objectLevel" size="small" :disabled="true" />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>


        <!-- 用户导入对话框 -->
        <el-dialog title="流程名称" :visible.sync="open" width="60%" append-to-body style="margin-top: 10vh;">

            <searchList ref="searchList" :typeData.sync="parentType" @changeParent="changeList"></searchList>

            <div slot="footer" class="dialog-footer">
                <el-button @click="open = false">取 消</el-button>
            </div>
        </el-dialog>

    </div>
</template>
  
<script>

import searchList from './searchList.vue';
import { reviewList } from "@/api/process/definition";

export default {
    name: 'ViewList',
    components: {
        searchList
    },
    data() {
        return {
            // 表单数据
            form: {
                approveName: "",
                approveLevel: undefined,
                type: undefined,
                status: 0,
                approveStepsDTOList: []
            },
            // 表单校验
            rules: {
                approveName: [
                    { required: true, message: '流程名称不能为空', trigger: "blur" }
                ],
                type: [
                    { required: true, message: '请选择流程类型', trigger: 'blur' }
                ],
                approveLevel: [
                    { required: true, message: '请选择审核层级', trigger: 'blur' }
                ],
            },
            open: false,
            options: [{
                value: 0,
                label: '审批完成后发布'
            }, {
                value: 1,
                label: '审批完成后待发布'
            },],
            options2: [{
                value: 1,
                label: '一审'
            }, {
                value: 2,
                label: '二审'
            }, {
                value: 3,
                label: '三审'
            }, {
                value: 4,
                label: '四审'
            }, {
                value: 5,
                label: '五审'
            }],
            options3: [{
                value: 0,
                label: '用户'
            }, {
                value: 1,
                label: '角色'
            },],
            parentType: {},
            approveId: null,
        }
    },
    created() {

    },
    watch: {
        // 'form.approveLevel': function (newVal, oldVal) {
        //     // 通过父组件传递来的approveId，判断是否是修改
        //     // console.log(this.approveId);
        //     // console.log(newVal, oldVal)
        //     if (this.approveId == null) {
        //         this.form.approveStepsDTOList = []
        //         for (let i = 0; i < newVal; i++) {
        //             this.form.approveStepsDTOList.push({
        //                 objectType: '0',
        //                 objectId: '',
        //                 objectLevel: i + 1,
        //                 objectName: '111111'
        //             })
        //         }
        //     }
        // },
    },
    methods: {
        change(newVal) {
            // 通过父组件传递来的approveId，判断是否是修改
            // console.log(this.approveId);
            // console.log(newVal, oldVal)
            console.log(newVal)
            console.log(this.approveId)
            // if (this.approveId == null) {
            this.form.approveStepsDTOList = []
            for (let i = 0; i < newVal; i++) {
                this.form.approveStepsDTOList.push({
                    objectType: 0,
                    objectId: '',
                    objectLevel: i + 1,
                    objectName: ''
                })
            }
            console.log(this.form)
            // }
        },
        init(approveId) {
            // console.log('父组件传递的', approveId);
            this.approveId = approveId
            if (approveId !== null) {
                reviewList(approveId).then((res) => {
                    // console.log(res);
                    this.form = res.data
                })
            } else {
                this.form = {
                    approveName: "",
                    approveLevel: undefined,
                    type: undefined,
                    status: 0,
                    approveStepsDTOList: []
                }
            }
        },
        handleFocus(index, item) {
            console.log(index, item)
            this.parentType = {
                type: item.objectType,
                index: index
            }
            this.open = true
        },
        changeList(childData) {
            this.open = false
            console.log('childData', childData);
            console.log('test', this.form.approveStepsDTOList)
            this.form.approveStepsDTOList[childData.index].objectId = childData.id
            this.form.approveStepsDTOList[childData.index].objectName = childData.name
        },
        checkInput() {
            let inputData = {
                flag: '',
                form: this.form,
                approveId: this.approveId
            }
            this.$refs['ruleForm'].validate((valid) => {
                if (valid) {
                    inputData.flag = true
                } else {
                    inputData.flag = false
                }
            })
            return inputData
        },

    }

}
</script>
  