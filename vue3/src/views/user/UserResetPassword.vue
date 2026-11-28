<script setup>
import { ref } from 'vue'
import { Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userUpdatePwdService } from '@/api/user.js'
import { useTokenStore } from '@/stores/token.js'
import { userUserInfoStore } from '@/stores/userInfo.js'

//路由与状态实例
const router = useRouter()
const tokenStore = useTokenStore()
const userInfoStore = userUserInfoStore()

//表单实例
const formRef = ref()

//修改密码表单数据模型
const pwdForm = ref({
    old_pwd: '',
    new_pwd: '',
    re_pwd: ''
})

//确认密码校验
const checkRePwd = (rules, value, callback) => {
    if (value === '') {
        callback(new Error('请再次输入新密码'))
    } else if (value !== pwdForm.value.new_pwd) {
        callback(new Error('两次输入的新密码不一致'))
    } else {
        callback()
    }
}

//表单校验规则
const rules = {
    old_pwd: [
        { required: true, message: '请输入原密码', trigger: 'blur' },
        { min: 5, max: 16, message: '密码长度为 5-16 位非空字符', trigger: 'blur' }
    ],
    new_pwd: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 5, max: 16, message: '密码长度为 5-16 位非空字符', trigger: 'blur' }
    ],
    re_pwd: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        { validator: checkRePwd, trigger: 'blur' }
    ]
}

//提交修改
const updatePwd = async () => {
    try {
        await formRef.value.validate()
    } catch (e) {
        return
    }
    const result = await userUpdatePwdService(pwdForm.value)
    ElMessage.success(result.message ? result.message : '密码修改成功，请重新登录')
    // 密码已修改，后端已注销当前令牌，前端同步清理并回到登录页
    tokenStore.removeToken()
    userInfoStore.removeInfo()
    router.push('/login')
}

//重置表单
const resetForm = () => {
    pwdForm.value = { old_pwd: '', new_pwd: '', re_pwd: '' }
    if (formRef.value) {
        formRef.value.clearValidate()
    }
}
</script>

<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>重置密码</span>
            </div>
        </template>
        <el-row>
            <el-col :span="12">
                <el-form ref="formRef" :model="pwdForm" :rules="rules" label-width="120px" size="large">
                    <el-form-item label="原密码" prop="old_pwd">
                        <el-input :prefix-icon="Lock" type="password" show-password
                                  placeholder="请输入原密码" v-model="pwdForm.old_pwd"></el-input>
                    </el-form-item>
                    <el-form-item label="新密码" prop="new_pwd">
                        <el-input :prefix-icon="Lock" type="password" show-password
                                  placeholder="请输入新密码（5-16 位）" v-model="pwdForm.new_pwd"></el-input>
                    </el-form-item>
                    <el-form-item label="确认新密码" prop="re_pwd">
                        <el-input :prefix-icon="Lock" type="password" show-password
                                  placeholder="请再次输入新密码" v-model="pwdForm.re_pwd"></el-input>
                    </el-form-item>
                    <el-form-item>
                        <el-button type="primary" @click="updatePwd">确认修改</el-button>
                        <el-button @click="resetForm">重置</el-button>
                    </el-form-item>
                    <el-form-item>
                        <span class="tip">修改成功后当前登录状态会立即失效，需要使用新密码重新登录。</span>
                    </el-form-item>
                </el-form>
            </el-col>
        </el-row>
    </el-card>
</template>

<style lang="scss" scoped>
.page-container {
    min-height: 100%;
    box-sizing: border-box;

    .header {
        display: flex;
        align-items: center;
        justify-content: space-between;
    }

    .tip {
        font-size: 12px;
        color: #909399;
    }
}
</style>
