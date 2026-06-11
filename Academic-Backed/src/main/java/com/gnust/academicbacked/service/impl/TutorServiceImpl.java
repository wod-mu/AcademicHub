package com.gnust.academicbacked.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gnust.academicbacked.mapper.SubjectMapper;
import com.gnust.academicbacked.mapper.TeacherVerificationMapper;
import com.gnust.academicbacked.mapper.TutorMapper;
import com.gnust.academicbacked.mapper.UserMapper;
import com.gnust.academicbacked.pojo.dto.TeacherVerificationDTO;
import com.gnust.academicbacked.pojo.dto.TutorInfoDTO;
import com.gnust.academicbacked.pojo.dto.TutorPageInfoDTO;
import com.gnust.academicbacked.pojo.entity.Subject;
import com.gnust.academicbacked.pojo.entity.TeacherVerification;
import com.gnust.academicbacked.pojo.entity.TutorInfo;
import com.gnust.academicbacked.pojo.entity.User;
import com.gnust.academicbacked.pojo.enums.IdentityType;
import com.gnust.academicbacked.pojo.enums.TeachingMethod;
import com.gnust.academicbacked.pojo.enums.VerifyStatus;
import com.gnust.academicbacked.pojo.vo.TutorInfoVO;
import com.gnust.academicbacked.pojo.vo.TutorPageInfoVO;
import com.gnust.academicbacked.service.TutorService;
import com.gnust.academicbacked.utils.JwtUtil;
import com.gnust.academicbacked.utils.OssUtil;
import com.gnust.academicbacked.utils.RedisUtil;
import com.gnust.academicbacked.utils.TencentMapUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TutorServiceImpl implements TutorService {

    @Autowired
    private TutorMapper tutorMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SubjectMapper subjectMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private OssUtil ossUtil;
    @Autowired
    private TeacherVerificationMapper teacherVerificationMapper;

    @Override
    public TutorInfoVO saveTutor(TutorInfoDTO tutorInfoDTO, String token) {
        //查询用户信息
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);

        //判断该用户是否认证家教信息
        QueryWrapper<TeacherVerification> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        TeacherVerification teacherVerification = teacherVerificationMapper.selectOne(queryWrapper1);
        if (teacherVerification == null) {
            throw new RuntimeException("请先认证家教信息");
        }
        if (teacherVerification.getVerifyStatus() != VerifyStatus.APPROVED) {
            throw new RuntimeException("家教信息审核中或未通过");
        }


        //处理dto数据
        Date birthDate = tutorInfoDTO.getBirthDate();
        String address = tutorInfoDTO.getAddress();
        IdentityType identity = tutorInfoDTO.getIdentity();
        Set<TeachingMethod> teachMethod = tutorInfoDTO.getTeachingMethod();
        List<Integer> subjectIds = tutorInfoDTO.getSubjectIds();
        Integer hourlyRate = tutorInfoDTO.getHourlyRate();
        String salaryRemark = tutorInfoDTO.getSalaryRemark();
        String availableTime = tutorInfoDTO.getAvailableTime();
        String description = tutorInfoDTO.getDescription();

        //查询该用户是否有家教信息,有则更新,没有则插入
        QueryWrapper<TutorInfo> queryWrapper2 = new QueryWrapper<>();
        queryWrapper2.eq("user_id", user.getId());
        TutorInfo tutorInfo = tutorMapper.selectOne(queryWrapper2);
        if (tutorInfo == null) {
            //保存家教信息
            tutorInfo = new TutorInfo();
            tutorInfo.setUserId(user.getId());
            tutorInfo.setBirthDate(birthDate);
            tutorInfo.setAddress(address);
            tutorInfo.setIdentity(identity);
            tutorInfo.setTeachingMethod(teachMethod);
            tutorInfo.setSubjectIds(subjectIds);
            tutorInfo.setHourlyRate(hourlyRate);
            tutorInfo.setSalaryRemark(salaryRemark);
            tutorInfo.setAvailableTime(availableTime);
            tutorInfo.setDescription(description);
            tutorInfo.setStatus(1);
            tutorInfo.setCreateTime(new Date());
            tutorInfo.setUpdateTime(new Date());
            tutorMapper.insert(tutorInfo);
        } else {
            //更新家教信息
            tutorInfo.setBirthDate(birthDate);
            tutorInfo.setAddress(address);
            tutorInfo.setIdentity(identity);
            tutorInfo.setTeachingMethod(teachMethod);
            tutorInfo.setSubjectIds(subjectIds);
            tutorInfo.setHourlyRate(hourlyRate);
            tutorInfo.setSalaryRemark(salaryRemark);
            tutorInfo.setAvailableTime(availableTime);
            tutorInfo.setDescription(description);
            tutorInfo.setStatus(1);
            tutorInfo.setUpdateTime(new Date());
            tutorMapper.updateById(tutorInfo);
        }

        TutorInfoVO tutorInfoVO = new TutorInfoVO();

        BeanUtils.copyProperties(tutorInfo, tutorInfoVO);
        return tutorInfoVO;

    }

    @Override
    public TutorInfoVO updateStatus(String token) {
        //查询用户信息
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        //查询该用户是否有家教信息
        QueryWrapper<TutorInfo> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        TutorInfo tutorInfo = tutorMapper.selectOne(queryWrapper1);
        if (tutorInfo != null) {
            //不在审核中
            if (tutorInfo.getStatus() != 1) {
                //更新家教信息启用状态
                tutorInfo.setStatus(tutorInfo.getStatus() == 2 ? 3 : 2);
                tutorMapper.updateById(tutorInfo);
                //转vo对象
                TutorInfoVO tutorInfoVO = new TutorInfoVO();
                BeanUtils.copyProperties(tutorInfo, tutorInfoVO);
                return tutorInfoVO;
            } else {
                throw new RuntimeException("家教信息正在审核中,无法修改状态");
            }
        } else {
            throw new RuntimeException("家教信息不存在,无法修改状态");
        }
    }

    @Override
    public List<TutorInfoVO> getAllEnableTutor() {
        //查询所有有效的家教信息
        QueryWrapper<TutorInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 2);
        List<TutorInfo> tutorInfos = tutorMapper.selectList(queryWrapper);
        //转vo对象
        List<TutorInfoVO> tutorInfoVOS = new ArrayList<>();
        for (TutorInfo tutorInfo : tutorInfos) {
            TutorInfoVO tutorInfoVO = new TutorInfoVO();
            BeanUtils.copyProperties(tutorInfo, tutorInfoVO);
            tutorInfoVOS.add(tutorInfoVO);
        }
        return tutorInfoVOS;
    }


    @Override
    public String uploadTutor(MultipartFile image, String token) {
        //验证用户
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        //上传认证照片到oss
        return ossUtil.uploadImage(image, "identity");
    }

    @Override
    public TeacherVerification verifyTutor(TeacherVerificationDTO teacherVerificationDTO, String token) {
        //查询用户信息
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);

        if (teacherVerificationDTO.getRealName() == null) {
            throw new RuntimeException("真实姓名不能为空");
        }
        if (teacherVerificationDTO.getIdCardFrontUrl() == null) {
            throw new RuntimeException("身份证正面照片不能为空");
        }
        if (teacherVerificationDTO.getIdCardBackUrl() == null) {
            throw new RuntimeException("身份证背面照片不能为空");
        }

        //查询家教认证信息
        QueryWrapper<TeacherVerification> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        TeacherVerification teacherVerification = teacherVerificationMapper.selectOne(queryWrapper1);
        if (teacherVerification == null) {
            //新增家教认证信息
            teacherVerification = new TeacherVerification();
            teacherVerification.setUserId(user.getId());
            teacherVerification.setRealName(teacherVerificationDTO.getRealName());
            teacherVerification.setIdCardFront(teacherVerificationDTO.getIdCardFrontUrl());
            teacherVerification.setIdCardBack(teacherVerificationDTO.getIdCardBackUrl());
            teacherVerification.setStudentCardPhoto(teacherVerificationDTO.getStudentCardPhotoUrl());
            teacherVerification.setTeacherCertPhoto(teacherVerificationDTO.getTeacherCertPhotoUrl());
            teacherVerification.setVerifyStatus(VerifyStatus.PENDING);
            teacherVerification.setCreateTime(new Date());
            teacherVerification.setUpdateTime(new Date());
            teacherVerificationMapper.insert(teacherVerification);
        } else {
            //更新家教认证信息
            teacherVerification.setRealName(teacherVerificationDTO.getRealName());
            teacherVerification.setIdCardFront(teacherVerificationDTO.getIdCardFrontUrl());
            teacherVerification.setIdCardBack(teacherVerificationDTO.getIdCardBackUrl());
            teacherVerification.setStudentCardPhoto(teacherVerificationDTO.getStudentCardPhotoUrl());
            teacherVerification.setTeacherCertPhoto(teacherVerificationDTO.getTeacherCertPhotoUrl());
            teacherVerification.setVerifyStatus(VerifyStatus.PENDING);
            teacherVerification.setRejectReason("");
            teacherVerification.setUpdateTime(new Date());
            teacherVerificationMapper.updateById(teacherVerification);
        }

        return teacherVerification;
    }

    @Override
    public TeacherVerification getTutorVerify(String token) {
        //查询用户信息
        String phone = jwtUtil.getMobileFromToken(token);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        //查询家教认证信息
        QueryWrapper<TeacherVerification> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", user.getId());
        TeacherVerification teacherVerification = teacherVerificationMapper.selectOne(queryWrapper1);
        if (teacherVerification != null) {
            return teacherVerification;
        } else {
            throw new RuntimeException("家教认证信息不存在");
        }
    }

    @Override
    public List<TutorPageInfoVO> getAllEnableTutorByPage(TutorPageInfoDTO tutorPageInfoDTO, String token) {

        // 1. 验证分页参数
        if (!tutorPageInfoDTO.validatePageParams()) {
            throw new RuntimeException("分页参数错误");
        }

        //构建查询条件
        LambdaQueryWrapper<TutorInfo> queryWrapper = new LambdaQueryWrapper<>();
        //查询有效的家教信息
        queryWrapper.eq(TutorInfo::getStatus, 2);

        //科目筛选
        if (tutorPageInfoDTO.hasSubjectFilter()) {
            //选择的科目id在教授科目id列表中
            queryWrapper.apply("JSON_CONTAINS(subject_ids, JSON_ARRAY({0}))", tutorPageInfoDTO.getSubjectId());
            log.info("subject_id:{}", tutorPageInfoDTO.getSubjectId());
        }
        //身份筛选
        if (tutorPageInfoDTO.hasIdentityFilter()) {
            queryWrapper.eq(TutorInfo::getIdentity, tutorPageInfoDTO.getIdentity());
        }
        //授课方式筛选
        if (tutorPageInfoDTO.hasTeachingMethodFilter()) {
            //获取查询参数
            queryWrapper.and(wrapper -> {
                for (TeachingMethod method : tutorPageInfoDTO.getTeachingMethods()) {
                    wrapper.apply("FIND_IN_SET({0}, teaching_method)", method.name());
                }
            });
            log.info("teaching_method:{}", tutorPageInfoDTO.getTeachingMethods());
        }

        //关键词搜索
        if (StringUtils.isNotBlank(tutorPageInfoDTO.getKeyword())) {
            //根据家教科目、简介关键词搜索
            queryWrapper.and(wrapper -> wrapper.like(TutorInfo::getSubjectIds, tutorPageInfoDTO.getKeyword())
                    .or()
                    .like(TutorInfo::getDescription, tutorPageInfoDTO.getKeyword()));
        }

        List<TutorInfo> tutorList;
        Map<Long, String> distanceMap;

        // 获取用户经纬度（如果有）
        Double latitude = tutorPageInfoDTO.getCurrentLatitude();
        Double longitude = tutorPageInfoDTO.getCurrentLongitude();

        // 处理距离排序的特殊情况
        if ("distance".equals(tutorPageInfoDTO.getSortType())) {
            if (latitude == null || longitude == null) {
                distanceMap = new HashMap<>();
                log.warn("距离排序缺少经纬度参数，使用默认排序");
                queryWrapper.orderByDesc(TutorInfo::getUpdateTime);

                // 正常分页查询
                Page<TutorInfo> page = new Page<>(tutorPageInfoDTO.getPageNum(), tutorPageInfoDTO.getPageSize());
                Page<TutorInfo> tutorPage = tutorMapper.selectPage(page, queryWrapper);
                tutorList = tutorPage.getRecords();

                // 即使没有经纬度，也要为每个家教设置"距离未知"
                if (!tutorList.isEmpty()) {
                    for (TutorInfo tutor : tutorList) {
                        distanceMap.put(tutor.getId(), "距离未知");
                    }
                }
            } else {
                // 距离排序：先查询所有符合条件的家教，计算距离并排序，再手动分页
                List<TutorInfo> allTutors = tutorMapper.selectList(queryWrapper);

                if (allTutors.isEmpty()) {
                    return Collections.emptyList();
                }

                log.info("距离排序：查询到{}个家教，开始计算距离", allTutors.size());

                // 计算所有家教的距离并排序
                List<TutorWithDistance> tutorsWithDistance = allTutors.parallelStream()
                        .map(tutor -> {
                            String distance = calculateTutorDistance(tutor, latitude, longitude);
                            return new TutorWithDistance(tutor, distance);
                        })
                        .sorted((t1, t2) -> compareDistances(t1.getDistance(), t2.getDistance()))
                        .collect(Collectors.toList());

                // 手动分页
                int pageSize = tutorPageInfoDTO.getPageSize();
                int pageNum = tutorPageInfoDTO.getPageNum();
                int start = (pageNum - 1) * pageSize;
                int end = Math.min(start + pageSize, tutorsWithDistance.size());

                if (start >= tutorsWithDistance.size()) {
                    return Collections.emptyList();
                }

                List<TutorWithDistance> pageData = tutorsWithDistance.subList(start, end);

                // 提取排序后的家教列表和距离信息
                tutorList = pageData.stream()
                        .map(TutorWithDistance::getTutorInfo)
                        .collect(Collectors.toList());

                distanceMap = pageData.stream()
                        .collect(Collectors.toMap(
                                t -> t.getTutorInfo().getId(),
                                TutorWithDistance::getDistance
                        ));

                log.info("距离排序：第{}页，显示{}条数据", pageNum, tutorList.size());
            }
        } else {
            distanceMap = new HashMap<>();
            // 其他排序方式
            switch (tutorPageInfoDTO.getSortType()) {
                case "price-low":
                    queryWrapper.orderByAsc(TutorInfo::getHourlyRate);
                    break;
                case "price-high":
                    queryWrapper.orderByDesc(TutorInfo::getHourlyRate);
                    break;
                case "smart":
                default:
                    // 智能排序：最近更新
                    queryWrapper.orderByDesc(TutorInfo::getUpdateTime);
                    break;
            }

            // 分页查询
            Page<TutorInfo> page = new Page<>(tutorPageInfoDTO.getPageNum(), tutorPageInfoDTO.getPageSize());
            Page<TutorInfo> tutorPage = tutorMapper.selectPage(page, queryWrapper);
            tutorList = tutorPage.getRecords();

            // 非距离排序时，也要计算距离返回（如果有经纬度）
            if (!tutorList.isEmpty() && latitude != null && longitude != null) {
                log.info("非距离排序：为{}个家教计算距离", tutorList.size());
                // 并行计算当前页家教的距离
                tutorList.parallelStream().forEach(tutor -> {
                    String distance = calculateTutorDistance(tutor, latitude, longitude);
                    distanceMap.put(tutor.getId(), distance);
                });
            } else if (!tutorList.isEmpty()) {
                // 没有经纬度信息，设置默认距离显示
                for (TutorInfo tutor : tutorList) {
                    distanceMap.put(tutor.getId(), "距离未知");
                }
            }
        }

        if (tutorList.isEmpty()) {
            return Collections.emptyList();
        }

        //根据TutorInfo.userid获取对应用户信息
        // 获取所有用户的ID
        List<Long> userIds = tutorList.stream()
                .map(TutorInfo::getUserId)
                .distinct()
                .collect(Collectors.toList());
        // 批量查询用户信息
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // 是否有性别筛选
        if (tutorPageInfoDTO.hasGenderFilter()) {
            // 根据性别筛选用户
            userMap = userMap.entrySet().stream()
                    .filter(entry -> Objects.equals(entry.getValue().getGender(), tutorPageInfoDTO.getGender()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }


        if (userMap.isEmpty()) {
            return Collections.emptyList();
        }

        //根据userMap的userid查询教师的认证情况信息
        List<Long> authUserIds = new ArrayList<>(userMap.keySet());
        List<TeacherVerification> teacherVerifications = teacherVerificationMapper.selectList(
                new LambdaQueryWrapper<TeacherVerification>()
                        .in(TeacherVerification::getUserId, authUserIds)
        );
        Map<Long, TeacherVerification> teacherVerificationMap = teacherVerifications.stream()
                .collect(Collectors.toMap(TeacherVerification::getUserId, Function.identity()));

        //查询科目id列表的科目名称列表
        List<Integer> allSubjectIds = tutorList.stream()
                .filter(tutorInfo -> tutorInfo.getSubjectIds() != null)
                .flatMap(tutorInfo -> tutorInfo.getSubjectIds().stream())
                .collect(Collectors.toList());

        Map<Integer, String> subjectNameMap;

        if (!allSubjectIds.isEmpty()) {
            List<Subject> subjects = subjectMapper.selectByIdsOrdered(allSubjectIds);
            // 构建科目ID到名称的映射
            subjectNameMap = subjects.stream()
                    .collect(Collectors.toMap(
                            Subject::getId,
                            Subject::getName
                    ));
        } else {
            subjectNameMap = new HashMap<>();
        }

        // 封装vo对象
        Map<Long, User> finalUserMap = userMap;
        List<TutorPageInfoVO> tutorPageInfoVOList = tutorList.stream()
                .map(tutorInfo -> {
                    //将tutorInfo转换为pageVO
                    TutorPageInfoVO vo = new TutorPageInfoVO();
                    BeanUtils.copyProperties(tutorInfo, vo);

                    //单独设置授课方式和授课科目列表的id和名称
                    vo.setTeachingMethod(tutorInfo.getTeachingMethod());
                    vo.setSubjectIds(tutorInfo.getSubjectIds());

                    // 设置距离信息（如果存在）
                    vo.setDistance(distanceMap.getOrDefault(tutorInfo.getId(), "距离未知"));

                    // 在转换过程中添加异常处理
                    try {
                        // 根据科目ID列表查询对应的科目名称列表
                        if (tutorInfo.getSubjectIds() != null && !tutorInfo.getSubjectIds().isEmpty()) {
                            List<String> subjectNames = tutorInfo.getSubjectIds().stream()
                                    .map(subjectId -> {
                                        String subjectName = subjectNameMap.get(subjectId);
                                        return subjectName != null ? subjectName : "未知科目(ID:" + subjectId + ")";
                                    })
                                    .collect(Collectors.toList());
                            vo.setSubjectNames(subjectNames);
                        } else {
                            vo.setSubjectNames(new ArrayList<>());
                        }
                    } catch (Exception e) {
                        log.error("处理科目名称时出错，tutorId: {}", tutorInfo.getId(), e);
                        vo.setSubjectNames(new ArrayList<>());
                    }

                    //设置用户信息
                    User user = finalUserMap.get(tutorInfo.getUserId());
                    if (user != null) {
                        vo.setNickname(user.getNickname());
                        vo.setAvatarUrl(user.getAvatarUrl());
                        vo.setGender(user.getGender());
                    }
                    //设置教师认证信息
                    TeacherVerification teacherVerification = teacherVerificationMap.get(tutorInfo.getUserId());
                    if (teacherVerification != null) {
                        if (Objects.equals(teacherVerification.getStudentCardPhoto(), "")) {
                            if (Objects.equals(teacherVerification.getTeacherCertPhoto(), "")) {
                                //身份证认证
                                vo.setVerifyStatus(0);
                            } else {
                                //教师证认证
                                vo.setVerifyStatus(2);
                            }
                        } else {
                            if (Objects.equals(teacherVerification.getTeacherCertPhoto(), "")) {
                                //学生证认证
                                vo.setVerifyStatus(1);
                            } else {
                                //学生证+教师证认证
                                vo.setVerifyStatus(2);
                            }
                        }
                    }
                    return vo;
                }).collect(Collectors.toList());

        log.info("tutorPageInfoVOList: {}", tutorPageInfoVOList);

        return tutorPageInfoVOList;
    }

    @Override
    public TutorPageInfoVO getTutorById(Integer id, String token) {
        //

        //获取家教信息
        TutorInfo tutorInfo = tutorMapper.selectById(id);
        if (tutorInfo == null) {
            throw new RuntimeException("家教信息不存在");
        }
        //获取用户信息
        User user = userMapper.selectById(tutorInfo.getUserId());
        if (user == null) {
            throw new RuntimeException("用户信息不存在");
        }
        //获取教师认证信息
        QueryWrapper<TeacherVerification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", tutorInfo.getUserId());
        TeacherVerification teacherVerification = teacherVerificationMapper.selectOne(queryWrapper);

        if (teacherVerification == null) {
            throw new RuntimeException("教师认证信息不存在");
        }
        //获取科目信息
        List<Integer> subjectIds = tutorInfo.getSubjectIds();
        List<String> subjectNames = new ArrayList<>();
        if (subjectIds != null && !subjectIds.isEmpty()) {
            subjectNames = subjectIds.stream().map(subjectId -> {
                Subject subject = subjectMapper.selectSubjectById(subjectId);
                return subject != null ? subject.getName() : "未知科目(ID:" + subjectId + ")";
            }).collect(Collectors.toList());
        }
        //获取家教距离,暂时不需要

        TutorPageInfoVO vo = new TutorPageInfoVO();
        vo.setId(tutorInfo.getId());
        vo.setUserId(tutorInfo.getUserId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setAddress(tutorInfo.getAddress());
        vo.setGender(user.getGender());
        vo.setIdentity(tutorInfo.getIdentity());
        vo.setTeachingMethod(tutorInfo.getTeachingMethod());
        //vo.setSubjectIds(subjectIds);
        vo.setSubjectNames(subjectNames);
        vo.setHourlyRate(tutorInfo.getHourlyRate());
        vo.setSalaryRemark(tutorInfo.getSalaryRemark());
        vo.setAvailableTime(tutorInfo.getAvailableTime());
        vo.setDescription(tutorInfo.getDescription());
        //vo.setStatus(2);

        //设置家教认证信息
        if (Objects.equals(teacherVerification.getStudentCardPhoto(), "")) {
            if (Objects.equals(teacherVerification.getTeacherCertPhoto(), "")) {
                //身份证认证
                vo.setVerifyStatus(0);
            } else {
                //教师证认证
                vo.setVerifyStatus(2);
            }
        } else {
            if (Objects.equals(teacherVerification.getTeacherCertPhoto(), "")) {
                //学生证认证
                vo.setVerifyStatus(1);
            } else
                //学生证+教师证认证
                vo.setVerifyStatus(2);
        }
        //vo.setCreateTime(tutorInfo.getCreateTime());
        //vo.setUpdateTime(tutorInfo.getUpdateTime());
        //vo.setDistance("距离未知");

        log.info("返回家教信息vo: {}", vo);

        return vo;
    }

    /**
     * 计算家教距离
     */
    private String calculateTutorDistance(TutorInfo tutor, Double userLat, Double userLng) {
        try {
            String address = tutor.getAddress();
            Map<String, Double> geocodedAddress = TencentMapUtil.geocodeAddress(address);

            // 直接使用地址计算距离
            return TencentMapUtil.calculateFormattedDistance(
                    userLat.toString(),
                    userLng.toString(),
                    geocodedAddress.get("lat").toString(),
                    geocodedAddress.get("lng").toString()
            );
        } catch (Exception e) {
            log.error("计算距离失败: 家教ID={}, 地址={}", tutor.getId(), tutor.getAddress(), e);
            return "距离未知";
        }
    }

    /**
     * 距离比较
     */
    private int compareDistances(String d1, String d2) {
        int priority1 = getDistancePriority(d1);
        int priority2 = getDistancePriority(d2);
        return Integer.compare(priority1, priority2);
    }

    /**
     * 获取距离优先级（数值越小优先级越高）
     */
    private int getDistancePriority(String distance) {
        if (distance == null) {
            return 999;
        }

        switch (distance) {
            case "<500m":
                return 1;
            case "<1km":
                return 2;
            case "<5km":
                return 3;
            case "<10km":
                return 4;
            case ">10km":
                return 5;
            case "距离未知":
                return 6;
            default:
                return 999;
        }
    }

    /**
     * 临时距离对象
     */
    @Data
    @AllArgsConstructor
    private static class TutorWithDistance {
        private TutorInfo tutorInfo;
        private String distance;
    }
}
