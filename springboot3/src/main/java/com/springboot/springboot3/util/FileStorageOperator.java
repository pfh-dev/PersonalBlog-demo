package com.springboot.springboot3.util;

/**
 * 文件存储抽象：由配置决定使用阿里云 OSS 还是本地磁盘，
 * Controller 只依赖本接口，便于测试与替换（策略模式）。
 */
public interface FileStorageOperator {

    /**
     * 保存文件并返回可直接访问的 URL。
     *
     * @param content          文件字节内容
     * @param originalFilename 原始文件名，用于提取扩展名
     * @return 可访问的绝对 URL（满足前端 @URL 校验）
     */
    String upload(byte[] content, String originalFilename) throws Exception;
}
