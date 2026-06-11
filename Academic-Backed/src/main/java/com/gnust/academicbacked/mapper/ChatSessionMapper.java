package com.gnust.academicbacked.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gnust.academicbacked.pojo.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

}