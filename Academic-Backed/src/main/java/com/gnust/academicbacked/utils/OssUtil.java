package com.gnust.academicbacked.utils;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.comm.ResponseMessage;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.gnust.academicbacked.pojo.properties.OssProperties;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Component
public class OssUtil {
    private final OssProperties ossProperties;
    private OSS ossClient;
    private long lastUsedTime;


    @Autowired
    public OssUtil(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
        this.ossClient = createOssClient();
        this.lastUsedTime = System.currentTimeMillis();
    }

    // 创建OSSClient实例
    private OSS createOssClient() {
        return new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getKeyId(),
                ossProperties.getKeySecret()
        );
    }

    // 获取OSSClient实例
    private OSS getOssClient() {
        long currentTime = System.currentTimeMillis();

        // 检查连接是否空闲超时
        if (currentTime - lastUsedTime > ossProperties.getIdleTimeout()) {
            shutdownClient();
            ossClient = createOssClient();
        }

        lastUsedTime = currentTime;
        return ossClient;
    }


    // 上传图片 type: 用户头像,轮播图,等等
    public String uploadImage(MultipartFile image,String type) {
        try {
            // 获取原始文件名
            String originalFilename = image.getOriginalFilename();
            // 生成图片文件名
            String fileName = generateImageFileName(originalFilename, type);
            // 上传文件
            return upload(image.getInputStream(), fileName);
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败", e);
        }
    }


    // 上传文件
    public String upload(InputStream inputStream, String fileName) {
        // 获取OSS
        OSS client = getOssClient();
        try {
            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getBucket(),
                    fileName,
                    inputStream
            );

            // 设置公共读权限
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setObjectAcl(CannedAccessControlList.PublicRead);
            putObjectRequest.setMetadata(metadata);

            // 执行上传
            PutObjectResult result = client.putObject(putObjectRequest);

            // 检查响应状态
            ResponseMessage response = result.getResponse();
            if (response != null && !response.isSuccessful()) {
                throw new RuntimeException("OSS上传失败: " + response.getErrorResponseAsString());
            }
            return ossProperties.getBucketUrl() + fileName;
        } finally {
            // 注意：这里不关闭客户端，由空闲超时机制管理
        }
    }

    // 生成图片文件名
    private String generateImageFileName(String originalFilename, String type) {
        // 获取文件扩展名
        String extension = FilenameUtils.getExtension(originalFilename);
        // 生成UUID作为文件名
        String uuid = UUID.randomUUID().toString().replace("-", "");
        // 生成日期目录
        String dateDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        // 拼接文件名
        return dateDir + "/img/" + type + "/" + uuid + (StringUtils.isNotBlank(extension) ? "." + extension : "");
    }


    // 生成带签名的URL
    public String generatePresignedUrl(String fileName, int expirationMinutes) {
        OSS client = getOssClient();
        try {
            // 移除bucketUrl前缀
            String objectName = fileName.replace(ossProperties.getBucketUrl(), "");

            // 生成带签名的URL
            Date expiration = new Date(System.currentTimeMillis() + (long) expirationMinutes * 60 * 1000);
            URL url = client.generatePresignedUrl(
                    ossProperties.getBucket(),
                    objectName,
                    expiration
            );
            return url.toString();
        } finally {
            // 注意：这里不关闭客户端
        }
    }


    // 删除文件
    public void delete(String fileUrl) {
        OSS client = getOssClient();
        try {
            // 从完整URL中提取对象名称
            String objectName = fileUrl.replace(ossProperties.getBucketUrl(), "");
            client.deleteObject(ossProperties.getBucket(), objectName);
        } finally {
            // 注意：这里不关闭客户端
        }
    }

    // 检查文件是否存在
    public boolean exists(String fileUrl) {
        OSS client = getOssClient();
        try {
            String objectName = fileUrl.replace(ossProperties.getBucketUrl(), "");
            return client.doesObjectExist(ossProperties.getBucket(), objectName);
        } finally {
            // 注意：这里不关闭客户端
        }
    }


    // 关闭OSSClient
    private void shutdownClient() {
        if (ossClient != null) {
            ossClient.shutdown();
            ossClient = null;
        }
    }

    // 关闭自动消毁
    @PreDestroy
    public void destroy() {
        shutdownClient();
    }
}
