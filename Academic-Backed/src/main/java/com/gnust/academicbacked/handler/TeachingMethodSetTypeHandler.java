package com.gnust.academicbacked.handler;

import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;

@MappedTypes(Set.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class TeachingMethodSetTypeHandler extends AbstractJsonTypeHandler<Set<TeachingMethod>> {

    private static final TypeReference<Set<TeachingMethod>> TYPE_REFERENCE = new TypeReference<Set<TeachingMethod>>() {};

    @Override
    protected Set<TeachingMethod> parse(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        // SET 类型在数据库中存储为逗号分隔的字符串，如 "ONLINE,OFFLINE"
        return Arrays.stream(json.split(","))
                .map(String::trim)
                .map(TeachingMethod::getByCode)
                .collect(Collectors.toSet());
    }

    @Override
    protected String toJson(Set<TeachingMethod> methods) {
        if (methods == null || methods.isEmpty()) {
            return null;
        }
        // 将 Set 转换为逗号分隔的字符串
        return methods.stream()
                .map(TeachingMethod::getCode)
                .collect(Collectors.joining(","));
    }
}