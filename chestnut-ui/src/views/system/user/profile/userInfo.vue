<template>
  <el-form ref="form" :model="userInfoData.user" :rules="rules" label-width="140px">
    <el-form-item label="姓名" prop="nickName">
      <el-input v-model="userInfoData.user.nickName" maxlength="30" />
    </el-form-item>
    <el-form-item label="登录名">
      <div class="el-input">{{ userInfoData.user.userName }}</div>
    </el-form-item>
    <el-form-item label="职务">
      <el-select v-model="userInfoData.user.postId" placeholder="请选择" style="margin-left: 20px">
        <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"> </el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="电话">
      <el-input v-model="userInfoData.user.landlineNumber" maxlength="11" />
    </el-form-item>
    <el-form-item label="手机">
      <el-input v-model="userInfoData.user.phoneNumber" maxlength="50" />
    </el-form-item>
    <el-form-item label="传真">
      <el-input v-model="userInfoData.user.fax" maxlength="50" />
    </el-form-item>
    <el-form-item label="电子邮箱">
      <el-input v-model="userInfoData.user.email" maxlength="50" />
    </el-form-item>
    <el-form-item label="QQ">
      <el-input v-model="userInfoData.user.qqNumber" maxlength="50" />
    </el-form-item>
    <el-form-item label="身份证">
      <el-input v-model="userInfoData.user.idCard" maxlength="50" />
    </el-form-item>

    <el-form-item label="所属机构">
      <div class="el-input">{{ userInfoData.user.deptName }}</div>
    </el-form-item>
    <el-form-item label="所属角色">
      <div class="el-input">{{ userInfoData.roleGroup }}</div>
    </el-form-item>
    <el-button type="primary" @click="submit">{{ $t('Common.Save') }}</el-button>
    <!-- <el-button type="danger" @click="close">{{ $t('Common.Close') }}</el-button> -->
  </el-form>
</template>

<style scoped>
  .el-input {
    margin-left: 20px;
  }

  .el-button {
    margin-left: 20px;
  }
</style>

<script>
  import { updateUserProfile } from '@/api/system/user'
  import { listPost } from '@/api/system/post'

  export default {
    props: {
      userInfoData: {
        type: Object,
      },
    },
    data() {
      return {
        options: [],
        // 表单校验
        rules: {
          nickName: [{ required: true, message: this.$t('AccountCenter.AccountEmptyTip'), trigger: 'blur' }],
          email: [
            { required: true, message: this.$t('AccountCenter.EmailEmptyTip'), trigger: 'blur' },
            {
              type: 'email',
              message: this.$t('AccountCenter.EmailRuleTip'),
              trigger: ['blur', 'change'],
            },
          ],
          phoneNumber: [
            { required: true, message: this.$t('AccountCenter.PhoneNumEmptyTip'), trigger: 'blur' },
            {
              pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
              message: this.$t('AccountCenter.PhoneNumRuleTip'),
              trigger: 'blur',
            },
          ],
        },
      }
    },
    created() {
      listPost().then(res => {
        res.data.rows.map(item => {
          this.options.push({
            label: item.postName,
            value: item.postId,
          })
        })
      })
    },
    methods: {
      submit() {
        this.$refs['form'].validate(valid => {
          if (valid) {
            updateUserProfile(this.userInfoData.user).then(response => {
              this.$modal.msgSuccess(response.msg)
            })
          }
        })
      },
      close() {
        this.$tab.closePage()
      },
    },
  }
</script>
