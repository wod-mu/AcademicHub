package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.dto.TeacherVerificationDTO;
import com.gnust.academicbacked.pojo.dto.TutorInfoDTO;
import com.gnust.academicbacked.pojo.dto.TutorPageInfoDTO;
import com.gnust.academicbacked.pojo.entity.TeacherVerification;
import com.gnust.academicbacked.pojo.vo.TutorInfoVO;
import com.gnust.academicbacked.pojo.vo.TutorPageInfoVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TutorService {
    TutorInfoVO saveTutor(TutorInfoDTO tutorInfoDTO, String token);

    TutorInfoVO updateStatus(String token);

    List<TutorInfoVO> getAllEnableTutor();

    String uploadTutor(MultipartFile image, String token);

    TeacherVerification verifyTutor(TeacherVerificationDTO teacherVerificationDTO, String token);

    TeacherVerification getTutorVerify(String token);

    List<TutorPageInfoVO> getAllEnableTutorByPage(TutorPageInfoDTO tutorPageInfoDTO, String token);

    TutorPageInfoVO getTutorById(Integer id, String token);
}
