package com.gnust.academicbacked.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gnust.academicbacked.pojo.entity.DemandInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DemandMapper extends BaseMapper<DemandInfo> {
}
