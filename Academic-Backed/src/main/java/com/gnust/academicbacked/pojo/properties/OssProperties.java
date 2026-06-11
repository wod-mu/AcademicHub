package com.gnust.academicbacked.pojo.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
@ConfigurationProperties(prefix = "oss")
public class OssProperties {
    private String bucket;
    private String bucketUrl;
    private String endpoint;
    private String keyId;
    private String keySecret;
    private long idleTimeout;
}
