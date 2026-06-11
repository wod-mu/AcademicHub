package com.gnust.academicbacked.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gnust.academicbacked.mapper.SubjectMapper;
import com.gnust.academicbacked.pojo.dto.SubjectDTO;
import com.gnust.academicbacked.pojo.entity.Subject;
import com.gnust.academicbacked.pojo.vo.SubjectVO;
import com.gnust.academicbacked.service.SubjectService;
import com.gnust.academicbacked.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SubjectServiceImpl implements SubjectService {

    private final RedisUtil redisUtil;
    private final SubjectMapper subjectMapper;

    @Autowired
    public SubjectServiceImpl(RedisUtil redisUtil, SubjectMapper subjectMapper) {
        this.redisUtil = redisUtil;
        this.subjectMapper = subjectMapper;
    }

    @Override
    @Transactional
    public List<SubjectVO> getSubjectList() {

        try {
            // 1.获取全部科目信息列表 按sort_order排序
            List<Subject> subjectList = subjectMapper.getSubjectList();

            // 2. 创建根节点映射 (ID -> SubjectVO)
            Map<Integer, SubjectVO> rootMap = new LinkedHashMap<>();

            // 3. 创建子节点列表映射 (ParentID -> List<SubjectVO>)
            Map<Integer, List<SubjectVO>> childrenMap = new HashMap<>();

            // 4. 遍历科目列表，构建根节点和子节点映射
            for (Subject subject : subjectList) {
                // 将Subject对象转换为SubjectVO对象
                SubjectVO subjectVO = new SubjectVO();
                subjectVO.setId(subject.getId());
                subjectVO.setName(subject.getName());
                subjectVO.setSortOrder(subject.getSortOrder());
                if (subject.getParentId() == null) {
                    rootMap.put(subject.getId(), subjectVO);
                } else {
                    childrenMap.computeIfAbsent(subject.getParentId(), k -> new ArrayList<>()).add(subjectVO);
                }
            }

            // 5. 将子节点挂载到对应的根节点
            for (Map.Entry<Integer, SubjectVO> entry : rootMap.entrySet()) {

                Integer rootId = entry.getKey();
                SubjectVO rootVO = entry.getValue();

                List<SubjectVO> children = childrenMap.get(rootId);

                if (children != null) {
                    children.sort(Comparator.comparingInt(SubjectVO::getSortOrder));
                    rootVO.setChildren(children);
                }
            }

            return rootMap.values().stream()
                    .sorted(Comparator.comparingInt(SubjectVO::getSortOrder))
                    .collect((Collectors.toList()));
        } catch (Exception e) {
            log.error("获取科目列表失败", e);
            throw new RuntimeException("获取科目列表失败");
        }
    }

    @Override
    @Transactional
    public SubjectVO addSubject(SubjectDTO subjectDTO) {
        try {
            // 1. 检查科目是否存在
            Subject subject = subjectMapper.selectSubjectByName(subjectDTO.getName());
            if (subject != null) {
                throw new RuntimeException("科目已存在");
            }
            // 2. 添加科目
            subject = new Subject();
            BeanUtils.copyProperties(subjectDTO, subject);
            subjectMapper.addSubject(subject);
            // 3. 返回添加的科目信息
            SubjectVO subjectVO = new SubjectVO();
            subject = subjectMapper.selectSubjectByName(subject.getName());
            BeanUtils.copyProperties(subject, subjectVO);
            return subjectVO;
        } catch (RuntimeException e) {
            log.error("添加科目失败", e);
            throw new RuntimeException("添加科目失败");
        }
    }

    @Override
    @Transactional
    public SubjectVO updateSubject(Integer id, SubjectDTO subjectDTO) {
        try {
            // 1. 检查科目是否存在
            Subject subject = subjectMapper.selectSubjectById(id);
            if (subject == null) {
                throw new RuntimeException("id为" + id + "科目不存在");
            }

            // 2. 更新科目信息
            subject.setId(id);
            BeanUtils.copyProperties(subjectDTO, subject);
            subjectMapper.updateSubjectById(subject);

            // 3. 返回更新后的科目信息
            SubjectVO subjectVO = new SubjectVO();
            subject = subjectMapper.selectSubjectById(id);

            BeanUtils.copyProperties(subject, subjectVO);
            return subjectVO;
        } catch (RuntimeException e) {
            log.error("更新科目失败", e);
            throw new RuntimeException("更新科目失败");
        }
    }

    @Override
    @Transactional
    public SubjectVO deleteSubject(Integer id) {
        try {
            // 1. 检查科目是否存在
            Subject subject = subjectMapper.selectSubjectById(id);

            if (subject == null) {
                throw new RuntimeException("id为" + id + "科目不存在");
            }

            // 2. 删除科目
            subjectMapper.deleteSubjectById(id);

            // 3. 返回删除的科目信息
            SubjectVO subjectVO = new SubjectVO();
            BeanUtils.copyProperties(subject, subjectVO);

            return subjectVO;
        } catch (RuntimeException e) {
            log.error("删除科目失败", e);
            throw new RuntimeException("删除科目失败");
        }
    }
}
