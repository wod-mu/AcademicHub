package com.gnust.academicbacked.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gnust.academicbacked.pojo.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
