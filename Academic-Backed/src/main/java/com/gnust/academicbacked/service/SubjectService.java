package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.dto.SubjectDTO;
import com.gnust.academicbacked.pojo.vo.SubjectVO;

import java.util.List;

public interface SubjectService {

    List<SubjectVO> getSubjectList();

    SubjectVO addSubject(SubjectDTO subjectDTO);

    SubjectVO updateSubject(Integer id, SubjectDTO subjectDTO);

    SubjectVO deleteSubject(Integer id);
}
