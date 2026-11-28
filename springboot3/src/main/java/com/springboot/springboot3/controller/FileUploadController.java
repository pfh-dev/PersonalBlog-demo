package com.springboot.springboot3.controller;

import com.springboot.springboot3.pojo.Result;
import com.springboot.springboot3.util.FileStorageOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class FileUploadController {

    @Autowired
    private FileStorageOperator fileStorageOperator;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        String url = fileStorageOperator.upload(file.getBytes(), file.getOriginalFilename());
        return Result.success(url);
    }
}
