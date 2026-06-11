package com.gnust.academicbacked.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherVerificationDTO {
    private String realName;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private String studentCardPhotoUrl;
    private String teacherCertPhotoUrl;
}
