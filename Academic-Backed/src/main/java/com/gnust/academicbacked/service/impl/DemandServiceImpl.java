package com.gnust.academicbacked.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gnust.academicbacked.mapper.DemandMapper;
import com.gnust.academicbacked.mapper.SubjectMapper;
import com.gnust.academicbacked.mapper.UserMapper;
import com.gnust.academicbacked.pojo.dto.DemandDTO;
import com.gnust.academicbacked.pojo.entity.DemandInfo;
import com.gnust.academicbacked.pojo.entity.User;
import com.gnust.academicbacked.pojo.vo.DemandVO;
import com.gnust.academicbacked.service.DemandService;
import com.gnust.academicbacked.utils.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class DemandServiceImpl implements DemandService {

    @Autowired
    private DemandMapper demandMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SubjectMapper subjectMapper;

    @Override
    public DemandVO publishDemand(DemandDTO demandDTO, String token) {
        //查询用户
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);

        //判断用户是否有需求
        QueryWrapper<DemandInfo> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        //queryWrapper1.eq("status", 1);
        DemandInfo demandInfo = demandMapper.selectOne(queryWrapper1);
        if (demandInfo == null) {
            //发布新需求
            demandInfo = new DemandInfo();
            demandInfo.setUserId(Long.valueOf(user.getId()));
            demandInfo.setSubjectId(demandDTO.getSubjectId());
            demandInfo.setName(demandDTO.getName());
            demandInfo.setPhone(demandDTO.getPhone());
            demandInfo.setHourlyRate(demandDTO.getHourlyRate());
            demandInfo.setAddress(demandDTO.getAddress());
            demandInfo.setTeachingTime(demandDTO.getTeachingTime());
            demandInfo.setRequirements(demandDTO.getRequirements());
            demandInfo.setStatus(1);
            demandInfo.setCreateTime(new Date());
            demandInfo.setUpdateTime(new Date());
            demandMapper.insert(demandInfo);
        }else{
            //更新需求
            demandInfo.setSubjectId(demandDTO.getSubjectId());
            demandInfo.setName(demandDTO.getName());
            demandInfo.setPhone(demandDTO.getPhone());
            demandInfo.setHourlyRate(demandDTO.getHourlyRate());
            demandInfo.setAddress(demandDTO.getAddress());
            demandInfo.setTeachingTime(demandDTO.getTeachingTime());
            demandInfo.setRequirements(demandDTO.getRequirements());
            demandInfo.setStatus(1);
            demandInfo.setUpdateTime(new Date());
            demandMapper.updateById(demandInfo);
        }
        //查询对应id科目名称
        String subjectName = subjectMapper.selectSubjectById(demandInfo.getSubjectId()).getName();
        //转vo
        DemandVO demandVO = new DemandVO();
        BeanUtils.copyProperties(demandInfo, demandVO);
        demandVO.setSubjectName(subjectName);
        return demandVO;
    }

    @Override
    public DemandVO getDemand(String token) {
        //查询用户
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        //查询需求
        QueryWrapper<DemandInfo> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        DemandInfo demandInfo = demandMapper.selectOne(queryWrapper1);

        if (demandInfo == null) {
            //没有需求
            throw new RuntimeException("您的需求还未发布");
        }

        //查询对应id科目名称
        String subjectName = subjectMapper.selectSubjectById(demandInfo.getSubjectId()).getName();

        //转vo
        DemandVO demandVO = new DemandVO();
        BeanUtils.copyProperties(demandInfo, demandVO);
        demandVO.setSubjectName(subjectName);
        return demandVO;
    }
}
