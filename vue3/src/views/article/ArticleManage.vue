<script setup>
import {Edit,Delete,Plus} from '@element-plus/icons-vue'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { QuillEditor } from '@vueup/vue-quill'
import { onMounted, ref } from 'vue'
import { articleCategoryListService,articleListService,articleAddService,articleUpdateService,articleDeleteService } from '@/api/article.js'
import { useTokenStore } from '@/stores/token.js'
import { ElMessage, ElMessageBox } from 'element-plus'
//文章数据模型
const articles = ref([])

//文章分类数据模型
const categorys = ref('')

//用户搜索选中的分类id
const categoryId = ref('')

//用户搜索时选中的发布状态
const state = ref('')

//弹窗开关模型
const visibleDrawer = ref(false)

//分页相关模型
const pageNum = ref(1)  //当前页
const total = ref(20)   //总页数
const pageSize = ref(10) //每页条数

//添加弹窗数据模型
const articleModel = ref({
    id:'',
    title:'',
    categoryId:'',
    coverImg:'',
    content:'',
    state:''
})

//添加弹窗表头模型
const title = ref('')

//token导入模型
const tokenStore = useTokenStore();

//获取文章分类的列表数据
const articleCategoryList = async () => {
    let result = await articleCategoryListService();
    categorys.value = result.data;
}

//获取文章列表数据
const articleList = async () => {
    let params = {
        pageNum:pageNum.value,
        pageSize:pageSize.value,
        categoryId:categoryId.value ? categoryId.value : null,
        state:state.value ? state.value : null
    }
    let result = await articleListService(params);

    total.value = result.data.total;
    articles.value = result.data.items;

    //给数据模型拓展一个categoryName，分类名称
    for(let i=0;i<articles.value.length;i++) {
        let article = articles.value[i];
        for(let j=0;j<categorys.value.length;j++) {
            if(categorys.value[j].id == article.categoryId){
                article.categoryName = categorys.value[j].categoryName
            }
        }
    }
}

//每页条数发生变化的时候调用
const onSizeChange = (size) => {
    pageSize.value = size
    articleList()
}

//页码发生变化的时候调用
const onCurrentChange = (num) => {
    pageNum.value = num
    articleList()
}

//图片上传成功的回调函数
const uploadSuccess = (result) => {
    articleModel.value.coverImg = result.data
}

//添加弹窗
const openDrawer = () => {
    title.value = '添加文章'
    visibleDrawer.value = true
}

//添加文章按钮
const addArticle = async (clickState) => {
    articleModel.value.state = clickState;
    let result = await articleAddService(articleModel.value);
    ElMessage.success(result.message ? result.message : '添加成功');
    visibleDrawer.value = false;
    articleList();
}
//编辑弹窗
const showDrawer = async (row) => {
    title.value = '编辑文章'
    visibleDrawer.value = true
    articleModel.value.id = row.id
    articleModel.value.title = row.title
    articleModel.value.categoryId = row.categoryId
    articleModel.value.coverImg = row.coverImg
    articleModel.value.content = row.content
    articleModel.value.state = row.state
}

//编辑文章按钮
const updateArticle = async (clickState) => {
    articleModel.value.state = clickState;
    let result = await articleUpdateService(articleModel.value);
    ElMessage.success(result.message ? result.message : '修改成功');
    articleList();
    visibleDrawer.value = false;
}

//删除文章按钮
const deleteArticle = (row) => {
    ElMessageBox.confirm('您确认要删除该文章吗？',"温馨提示",{
        confirmButtonText:'确认',
        cancelButtonText:'取消',
        type:'warning'
    }).then( async () => {
        try {
            let result = await articleDeleteService(row.id);
            ElMessage.success(result.message ? result.message : '删除成功');
            articleList();
        } catch (e) {
            // 业务错误已由请求拦截器提示
        }
    }).catch(() => {
        ElMessage.info('用户取消删除')
    })
}

//抽屉关闭的时候清空数据
// 抽屉关闭时，清空表单数据
const handleDrawerClose = () => {
    articleModel.value = {
        id: '',
        title: '',
        categoryId: '',
        coverImg: '',
        content: '',
        state: ''
    }
}

onMounted(() => {
    articleCategoryList();
    articleList();
})
</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>文章管理</span>
                <div class="extra">
                    <el-button type="primary" @click="openDrawer()">添加文章</el-button>
                </div>
            </div>
        </template>
        <!-- 搜索表单 -->
        <el-form inline>
            <el-form-item label="文章分类：">
                <el-select placeholder="请选择" v-model="categoryId" style="width: 200px;">
                    <el-option v-for="c in categorys" :key="c.id" :label="c.categoryName" :value="c.id">
                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="发布状态：">
                <el-select placeholder="请选择" v-model="state" style="width: 200px;">
                    <el-option label="已发布" value="已发布"></el-option>
                    <el-option label="草稿" value="草稿"></el-option>
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="articleList">搜索</el-button>
                <el-button @click="categoryId = ''; state = ''">重置</el-button>
            </el-form-item>
        </el-form>
        <!-- 文章列表 -->
        <el-table :data="articles" style="width: 100%" >
            <el-table-column label="文章标题" width="400" prop="title"></el-table-column>
            <el-table-column label="分类" prop="categoryName"></el-table-column>
            <el-table-column label="发表时间" prop="createTime" ></el-table-column>
            <el-table-column label="状态" prop="state"></el-table-column>
            <el-table-column label="操作" width="100">
                <template #default="{ row }">
                    <el-button :icon="Edit" circle plain type="primary" @click="showDrawer(row)"></el-button>
                    <el-button :icon="Delete" circle plain type="danger" @click="deleteArticle(row)"></el-button>
                </template>
            </el-table-column>
            <template #empty>
                <el-empty description="没有数据" />
            </template>
        </el-table>
        <!-- 分页条 -->
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[3, 5, 10, 15]"
            layout="jumper, total, sizes, prev, pager, next" background :total="total" @size-change="onSizeChange"
            @current-change="onCurrentChange" style="margin-top: 20px; justify-content: flex-end" />

        <!-- 抽屉 -->
        <el-drawer v-model="visibleDrawer" :title="title" direction="rtl" size="50%" destroy-on-close @closed="handleDrawerClose">
            <!-- 添加文章表单 -->
            <el-form :model="articleModel" label-width="100px">
                <el-form-item label="文章标题">
                    <el-input  placeholder="请输入标题" v-model="articleModel.title"></el-input>
                </el-form-item>
                <el-form-item label="文章分类">
                    <el-select placeholder="请选择" v-model="articleModel.categoryId">
                        <el-option v-for="c in categorys" :key="c.id" :label="c.categoryName" :value="c.id">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="文章封面">      
                    <!--:auto-upload="true"——>设置是否自动上传
                        action="/api/upload"——>服务器接口路径
                        name="file"——>设置上传的文件字段名
                        :headers="tokenStore.token"——>设置上传的请求头
                        :on-success="uploadSuccess"——>上传成功的回调函数-->
                    <el-upload class="avatar-uploader" :auto-upload="true" :show-file-list="false"
                    action="/api/upload"
                    name="file"
                    :headers="{'Authorization':tokenStore.token}"
                    :on-success="uploadSuccess"
                    >
                        <img v-if="articleModel.coverImg" :src="articleModel.coverImg"  class="avatar" />
                        <el-icon v-else class="avatar-uploader-icon">
                            <Plus />
                        </el-icon>
                    </el-upload>
                </el-form-item>
                <el-form-item label="文章内容">
                    <div class="editor">
                        <quill-editor theme="snow" v-model:content="articleModel.content" contentType="html">
                        </quill-editor>
                    </div>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="title == '添加文章' ? addArticle('已发布') : updateArticle('已发布')">发布</el-button>
                    <el-button type="info" @click="title == '添加文章' ? addArticle('草稿') : updateArticle('草稿')">草稿</el-button>
                </el-form-item>
            </el-form>
        </el-drawer>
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
}

/* 抽屉样式 */
.avatar-uploader {
    :deep() {
        .avatar {
            width: 178px;
            height: 178px;
            display: block;
        }

        .el-upload {
            border: 1px dashed var(--el-border-color);
            border-radius: 6px;
            cursor: pointer;
            position: relative;
            overflow: hidden;
            transition: var(--el-transition-duration-fast);
        }

        .el-upload:hover {
            border-color: var(--el-color-primary);
        }

        .el-icon.avatar-uploader-icon {
            font-size: 28px;
            color: #8c939d;
            width: 178px;
            height: 178px;
            text-align: center;
        }
    }
}

.editor {
    width: 100%;

    :deep(.ql-editor) {
        min-height: 200px;
    }
}
</style>