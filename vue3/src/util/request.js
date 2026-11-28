//定制请求的实例
import axios from 'axios';
import { ElMessage } from 'element-plus'
import { useTokenStore } from '@/stores/token.js'
import router from '@/router';

const baseURL = '/api';
const instance = axios.create({ baseURL })

//添加请求拦截器
instance.interceptors.request.use(
    (config) => {  //请求前的回调
        const tokenStore = useTokenStore();
        if (tokenStore.token) {  //判断是否存在token
            config.headers.Authorization = tokenStore.token
        }
        return config;
    },
    (err) => {  //错误后的回调
        return Promise.reject(err)
    }
)

//添加响应拦截器
instance.interceptors.response.use(
    result => {
        //判断业务状态码：0 成功，1 失败
        if (result.data.code === 0) {
            return result.data;
        }
        // 后端统一响应字段为 message（原实现误写成 msg，导致真实提示丢失）
        ElMessage.error(result.data.message ? result.data.message : '服务器异常');
        return Promise.reject(result.data);
    },
    err => {
        if (err.response && err.response.status === 401) {
            // 令牌过期或被注销：清理本地状态再跳转，避免携带失效令牌反复 401
            const tokenStore = useTokenStore();
            tokenStore.removeToken();
            ElMessage.error((err.response.data && err.response.data.message) || '请先登录');
            router.push('/login')
        } else {
            ElMessage.error((err.response && err.response.data && err.response.data.message) || '服务器异常');
        }
        return Promise.reject(err); //异步的状态转化成失败的状态
    }
)

export default instance;
