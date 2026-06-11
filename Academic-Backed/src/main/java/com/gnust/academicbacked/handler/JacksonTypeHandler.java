package com.gnust.academicbacked.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.List;

// 修改 JacksonTypeHandler 以处理 BLOB 字段
public class JacksonTypeHandler extends BaseTypeHandler<List<Integer>> {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i,
                                    List<Integer> parameter, JdbcType jdbcType) throws SQLException {
        try {
            String json = objectMapper.writeValueAsString(parameter);
            ps.setString(i, json);
        } catch (JsonProcessingException e) {
            throw new SQLException("Error converting list to JSON", e);
        }
    }

    @Override
    public List<Integer> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseValue(rs, columnName);
    }

    @Override
    public List<Integer> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseValue(rs, columnIndex);
    }

    @Override
    public List<Integer> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        // 对于 BLOB 字段，CallableStatement 的处理可能不同
        Blob blob = cs.getBlob(columnIndex);
        if (blob == null) {
            return null;
        }

        try {
            String json = new String(blob.getBytes(1, (int) blob.length()), StandardCharsets.UTF_8);
            return objectMapper.readValue(json, new TypeReference<List<Integer>>() {});
        } catch (Exception e) {
            throw new SQLException("Error parsing BLOB to list", e);
        }
    }

    private List<Integer> parseValue(ResultSet rs, String columnName) throws SQLException {
        // 尝试多种方式读取数据
        Object value = rs.getObject(columnName);
        return parseObject(value);
    }

    private List<Integer> parseValue(ResultSet rs, int columnIndex) throws SQLException {
        Object value = rs.getObject(columnIndex);
        return parseObject(value);
    }

    private List<Integer> parseObject(Object value) {
        if (value == null) {
            return null;
        }

        try {
            if (value instanceof String) {
                // 如果是字符串直接解析
                return objectMapper.readValue((String) value, new TypeReference<List<Integer>>() {});
            } else if (value instanceof Blob) {
                // 如果是 BLOB
                Blob blob = (Blob) value;
                String json = new String(blob.getBytes(1, (int) blob.length()), StandardCharsets.UTF_8);
                return objectMapper.readValue(json, new TypeReference<List<Integer>>() {});
            } else if (value instanceof byte[]) {
                // 如果是字节数组
                String json = new String((byte[]) value, StandardCharsets.UTF_8);
                return objectMapper.readValue(json, new TypeReference<List<Integer>>() {});
            } else {
                // 其他类型尝试直接转换
                return objectMapper.convertValue(value, new TypeReference<List<Integer>>() {});
            }
        } catch (Exception e) {
            throw new RuntimeException("Error parsing value to list: " + value, e);
        }
    }
}