package com.gnust.academicbacked.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gnust.academicbacked.pojo.entity.TutorInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TutorMapper extends BaseMapper<TutorInfo> {
}
