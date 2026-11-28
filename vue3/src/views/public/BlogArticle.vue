<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Back } from '@element-plus/icons-vue'
import { publicArticleDetailService } from '@/api/public.js'

const route = useRoute()
const router = useRouter()

const article = ref(null)
const loading = ref(true)
const errorMsg = ref('')

const loadArticle = async () => {
    loading.value = true
    try {
        const result = await publicArticleDetailService(route.params.id)
        article.value = result.data
    } catch (e) {
        errorMsg.value = '文章不存在或尚未发布'
    } finally {
        loading.value = false
    }
}

onMounted(loadArticle)
</script>

<template>
    <div class="article-page">
        <header class="topbar">
            <div class="brand" @click="router.push('/blog')">
                <span class="dot"></span>
                个人博客
            </div>
            <el-button text :icon="Back" @click="router.push('/blog')">返回列表</el-button>
        </header>

        <main class="wrap" v-loading="loading">
            <el-empty v-if="!loading && errorMsg" :description="errorMsg">
                <el-button type="primary" @click="router.push('/blog')">回到文章列表</el-button>
            </el-empty>

            <article v-else-if="article" class="post">
                <h1 class="post-title">{{ article.title }}</h1>
                <div class="post-meta">
                    <el-tag size="small" effect="plain">{{ article.categoryName }}</el-tag>
                    <span>作者：{{ article.authorName }}</span>
                    <span>更新于 {{ article.updateTime }}</span>
                </div>
                <img v-if="article.coverImg" class="post-cover" :src="article.coverImg" :alt="article.title" />
                <div class="post-content" v-html="article.content"></div>
            </article>
        </main>

        <footer class="footer">个人博客 · 软件工程大作业 Demo</footer>
    </div>
</template>

<style lang="scss" scoped>
.article-page {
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

.wrap {
    max-width: 860px;
    margin: 24px auto 0;
    padding: 0 16px;
    min-height: 300px;
}

.post {
    background: #fff;
    border-radius: 10px;
    padding: 36px 40px 44px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    .post-title {
        margin: 0 0 14px;
        font-size: 26px;
        color: #1f2937;
        line-height: 1.4;
    }

    .post-meta {
        display: flex;
        align-items: center;
        gap: 14px;
        color: #9ca3af;
        font-size: 13px;
        margin-bottom: 22px;
    }

    .post-cover {
        width: 100%;
        max-height: 380px;
        object-fit: cover;
        border-radius: 8px;
        margin-bottom: 24px;
        display: block;
    }

    .post-content {
        font-size: 15px;
        line-height: 1.9;
        color: #374151;
        word-break: break-word;

        :deep(img) {
            max-width: 100%;
        }

        :deep(p) {
            margin: 0 0 14px;
        }

        :deep(h1),
        :deep(h2),
        :deep(h3) {
            margin: 22px 0 12px;
        }

        :deep(blockquote) {
            margin: 14px 0;
            padding: 8px 16px;
            border-left: 3px solid #2563eb;
            background: #f8fafc;
            color: #4b5563;
        }

        :deep(pre) {
            background: #0f172a;
            color: #e2e8f0;
            padding: 14px 16px;
            border-radius: 6px;
            overflow-x: auto;
        }
    }
}

.footer {
    text-align: center;
    color: #9ca3af;
    font-size: 12px;
    margin-top: 36px;
}
</style>
