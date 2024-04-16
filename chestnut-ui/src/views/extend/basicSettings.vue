<template>
  <el-container class="app-container basicSettings">
    <el-tabs v-model="activeName" @tab-click="handleClick" class="tabs">
      <el-tab-pane label="基本属性设置" name="basic">
        <el-form ref="form" :model="basicForm" label-position="left" label-width="380px">
          <el-form-item label="组配分类必填">
            <el-switch v-model="basicForm.groupClassificationFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="主题分类必填">
            <el-switch v-model="basicForm.themeClassificationFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="体裁分类必填">
            <el-switch v-model="basicForm.genreClassificationFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="五分开分类必填">
            <el-switch v-model="basicForm.fivePublicClassificationFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="项目公开分类必填">
            <el-switch v-model="basicForm.projectPublicClassificationFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="有效性必填">
            <el-switch v-model="basicForm.validityFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="规范性文件登记号必填">
            <el-switch v-model="basicForm.normativeFileCodeFlag" active-color="#13ce66" />
          </el-form-item>
          <el-form-item label="站下所有xxgk信息排序方式">
            排序字段
            <el-select v-model="basicForm.xxgkSortOrderColumn" placeholder="请选择" class="ipt-width">
              <el-option v-for="item in sortOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>

            正倒序
            <el-select v-model="basicForm.xxgkSortOrderType" placeholder="请选择" class="ipt-width">
              <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="及时公开期限">
            <el-input v-model="basicForm.disclosureTerm" class="ipt-width"></el-input>
            单位：工作日（不填默认20个工作日）
          </el-form-item>
        </el-form>
        <div style="margin-top: 150px">
          <el-button type="primary" @click="saveSetting" v-hasPermi="['information:basicSetting:edit']">保存</el-button>
          <el-button type="default" @click="resetSetting">重置</el-button>
        </div>
      </el-tab-pane>
      <el-tab-pane label="节假日设置" name="holiday">
        <div style="margin-top: 10px" class="fontColor">时间格式为: 2008-08-08，若有多个日期请以(英文)逗号隔开</div>
        <el-input type="textarea" :rows="10" v-model="festivalHoliday" class="textarea-style"> </el-input>
        <div class="fontColor">设置需作为工作日的周六、周日</div>
        <el-input type="textarea" :rows="10" v-model="satSun" class="textarea-style"> </el-input>
        <div style="margin-top: 75px">
          <el-button type="primary" @click="saveHoliday" v-hasPermi="['information:basicSetting:edit']">保存</el-button>
          <el-button type="default" @click="resetHoliday">重置</el-button>
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-container>
</template>

<script>
  import { getBasicSetting, SaveBasicSetting } from '@/api/extend/basicSetting'

  export default {
    name: 'basicSettings',
    data() {
      return {
        activeName: 'basic',
        basicForm: {},
        festivalHoliday: undefined,
        satSun: undefined,
        sortOptions: [
          {
            value: 0,
            label: '索引库默认',
          },
          {
            value: 1,
            label: '成文日期',
          },
          {
            value: 2,
            label: '显示时间',
          },
          {
            value: 3,
            label: '信息顺序号',
          },
        ],
        orderOptions: [
          {
            value: 0,
            label: '倒序',
          },
          {
            value: 1,
            label: '正序',
          },
        ],
      }
    },
    mounted() {
      getBasicSetting().then(res => {
        this.basicForm = res.data
        this.festivalHoliday = res.data.festivalHoliday
        this.satSun = res.data.satSun
        for (const key in this.basicForm) {
          if (this.basicForm[key] == 'N') {
            this.basicForm[key] = false
          }
          if (this.basicForm[key] == 'Y') {
            this.basicForm[key] = true
          }
        }
      })
    },
    methods: {
      handleClick() {},
      saveSetting() {
        let params = {
          id: this.basicForm.id,
          disclosureTerm: this.basicForm.disclosureTerm,
          fivePublicClassificationFlag: this.basicForm.fivePublicClassificationFlag ? 'Y' : 'N',
          genreClassificationFlag: this.basicForm.genreClassificationFlag ? 'Y' : 'N',
          groupClassificationFlag: this.basicForm.groupClassificationFlag ? 'Y' : 'N',
          normativeFileCodeFlag: this.basicForm.normativeFileCodeFlag ? 'Y' : 'N',
          projectPublicClassificationFlag: this.basicForm.projectPublicClassificationFlag ? 'Y' : 'N',
          themeClassificationFlag: this.basicForm.themeClassificationFlag ? 'Y' : 'N',
          validityFlag: this.basicForm.validityFlag ? 'Y' : 'N',
          xxgkSortOrderColumn: this.basicForm.xxgkSortOrderColumn,
          xxgkSortOrderType: this.basicForm.xxgkSortOrderType,
        }
        SaveBasicSetting(params).then(res => {
          if (res.code == 200) {
            this.$message({
              message: '保存成功',
              type: 'success',
            })
          }
        })
      },
      saveHoliday() {
        let params = {
          festivalHoliday: this.festivalHoliday,
          satSun: this.satSun,
          id: this.basicForm.id,
        }
        SaveBasicSetting(params).then(res => {
          if (res.code == 200) {
            this.$message({
              message: '保存成功',
              type: 'success',
            })
          }
        })
      },
      resetSetting() {
        this.basicForm = {
          disclosureTerm: 20,
          fivePublicClassificationFlag: 'N',
          genreClassificationFlag: 'N',
          groupClassificationFlag: 'N',
          normativeFileCodeFlag: 'N',
          projectPublicClassificationFlag: 'N',
          themeClassificationFlag: 'N',
          validityFlag: 'N',
          xxgkSortOrderColumn: 0,
          xxgkSortOrderType: 0,
        }
      },
      resetHoliday() {
        this.festivalHoliday = undefined
        this.satSun = undefined
      },
    },
  }
</script>

<style lang="scss">
  .basicSettings {
    color: #6a6a6a;

    .tabs {
      width: 100%;
    }

    .ipt-width {
      width: 120px;
    }

    .textarea-style {
      width: 700px;
      margin: 20px 0;
    }

    .fontColor {
      color: #444;
    }
  }
</style>
