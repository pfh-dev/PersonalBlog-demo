<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search, EditPen } from '@element-plus/icons-vue'
import { publicArticleListService, publicCategoryListService } from '@/api/public.js'
import { useTokenStore } from '@/stores/token.js'

const router = useRouter()
const tokenStore = useTokenStore()

// 列表与分类
const articles = ref([])
const categories = ref([])

// 查询条件与分页
const categoryId = ref('')
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)

// 加载中标记，避免空态闪烁
const loading = ref(false)

// 把富文本正文转成纯文本摘要
const excerpt = (html) => {
    const text = (html || '').replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim()
    return text.length > 76 ? text.slice(0, 76) + '…' : text
}

// 拉取文章列表
const loadArticles = async () => {
    loading.value = true
    try {
        const result = await publicArticleListService({
            pageNum: pageNum.value,
            pageSize: pageSize.value,
            categoryId: categoryId.value || null,
            keyword: keyword.value || null
        })
        articles.value = result.data.items
        total.value = result.data.total
    } finally {
        loading.value = false
    }
}

// 拉取分类（用于筛选条）
const loadCategories = async () => {
    const result = await publicCategoryListService()
    categories.value = result.data || []
}

// 选择分类后回到第一页
const selectCategory = (id) => {
    categoryId.value = id
    pageNum.value = 1
    loadArticles()
}

// 搜索
const search = () => {
    pageNum.value = 1
    loadArticles()
}

// 重置筛选
const resetFilter = () => {
    categoryId.value = ''
    keyword.value = ''
    pageNum.value = 1
    loadArticles()
}

const goDetail = (id) => {
    router.push('/blog/article/' + id)
}

// 已登录直接进后台，未登录去登录页
const goAdmin = () => {
    router.push(tokenStore.token ? '/' : '/login')
}

const onCurrentChange = (num) => {
    pageNum.value = num
    loadArticles()
}

onMounted(() => {
    loadCategories()
    loadArticles()
})
</script>

<template>
    <div class="blog">
        <!-- 顶部导航 -->
        <header class="topbar">
            <div class="brand" @click="router.push('/blog')">
                <span class="dot"></span>
                个人博客
            </div>
            <div class="actions">
                <el-button text @click="goAdmin">
                    <el-icon><EditPen /></el-icon>
                    {{ tokenStore.token ? '进入后台' : '登录 / 注册' }}
                </el-button>
            </div>
        </header>

        <!-- 头图区 -->
        <section class="hero">
            <h1>记录与分享</h1>
            <p>这里收录了已经发布的文章，按分类浏览，或直接搜索关键词。</p>
        </section>

        <!-- 筛选 -->
        <section class="filters">
            <div class="chips">
                <span :class="['chip', categoryId === '' ? 'active' : '']" @click="selectCategory('')">全部</span>
                <span v-for="c in categories" :key="c.id" :class="['chip', categoryId === c.id ? 'active' : '']"
                      @click="selectCategory(c.id)">{{ c.categoryName }}</span>
            </div>
            <div class="search">
                <el-input v-model="keyword" placeholder="搜索标题或正文" clearable style="width: 240px"
                          @keyup.enter="search" @clear="search"></el-input>
                <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
                <el-button text @click="resetFilter">重置</el-button>
            </div>
        </section>

        <!-- 文章卡片 -->
        <section v-loading="loading" class="list">
            <el-empty v-if="!loading && articles.length === 0" description="暂时还没有已发布的文章" />
            <el-row :gutter="20">
                <el-col v-for="item in articles" :key="item.id" :xs="24" :sm="12" :md="8">
                    <el-card class="card" shadow="hover" :body-style="{ padding: '0px' }" @click="goDetail(item.id)">
                        <img class="cover" :src="item.coverImg" :alt="item.title" />
                        <div class="card-body">
                            <h3 class="title">{{ item.title }}</h3>
                            <p class="excerpt">{{ excerpt(item.content) }}</p>
                            <div class="meta">
                                <el-tag size="small" effect="plain">{{ item.categoryName }}</el-tag>
                                <span>{{ item.authorName }}</span>
                                <span>{{ item.updateTime }}</span>
                            </div>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
        </section>

        <!-- 分页 -->
        <div class="pager" v-if="total > pageSize">
            <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                           :current-page="pageNum" @current-change="onCurrentChange" />
        </div>

        <footer class="footer">个人博客 · 软件工程大作业 Demo</footer>
    </div>
</template>

<style lang="scss" scoped>
.blog {
    min-height: 100vh;
    background: #f5f7fa;
    padding-bottom: 40px;
}

.topbar {
    height: 60px;
    padding: 0 32px;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);

    .brand {
        font-size: 18px;
        font-weight: 700;
        color: #1f3a5f;
        display: flex;
        align-items: center;
        cursor: pointer;

        .dot {
            width: 10px;
            height: 10px;
            border-radius: 50%;
            background: #2563eb;
            margin-right: 10px;
        }
    }
}

.hero {
    padding: 48px 32px 28px;
    text-align: center;

    h1 {
        margin: 0 0 12px;
        font-size: 30px;
        color: #1f2937;
        letter-spacing: 2px;
    }

    p {
        margin: 0;
        color: #6b7280;
        font-size: 14px;
    }
}

.filters {
    max-width: 1180px;
    margin: 0 auto 18px;
    padding: 0 16px;
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    align-items: center;
    justify-content: space-between;

    .chips {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;

        .chip {
            padding: 5px 14px;
            border-radius: 999px;
            background: #fff;
            color: #4b5563;
            font-size: 13px;
            cursor: pointer;
            border: 1px solid #e5e7eb;

            &.active {
                background: #2563eb;
                color: #fff;
                border-color: #2563eb;
            }
        }
    }

    .search {
        display: flex;
        gap: 8px;
        align-items: center;
    }
}

.list {
    max-width: 1180px;
    margin: 0 auto;
    padding: 0 16px;
    min-height: 200px;

    .card {
        margin-bottom: 20px;
        cursor: pointer;
        overflow: hidden;

        .cover {
            width: 100%;
            height: 168px;
            object-fit: cover;
            display: block;
        }

        .card-body {
            padding: 14px 16px 16px;
        }

        .title {
            margin: 0 0 8px;
            font-size: 16px;
            color: #1f2937;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }

        .excerpt {
            margin: 0 0 12px;
            font-size: 13px;
            line-height: 1.6;
            color: #6b7280;
            height: 42px;
            overflow: hidden;
        }

        .meta {
            display: flex;
            align-items: center;
            gap: 10px;
            font-size: 12px;
            color: #9ca3af;
        }
    }
}

.pager {
    display: flex;
    justify-content: center;
    margin-top: 6px;
}

.footer {
    text-align: center;
    color: #9ca3af;
    font-size: 12px;
    margin-top: 36px;
}
</style>
