package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.entity.User;
import com.gnust.academicbacked.pojo.enums.UserType;
import com.gnust.academicbacked.pojo.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    UserVO login(String phone);

    UserVO logout(String token);

    String updateAvatar(MultipartFile avatarImage, String token);

    UserVO update(String nickname, Integer gender, UserType userType, String description, String token);

    UserVO verifyToken(String token);

    /**
     * 根据手机号获取用户ID
     */
    Long getUserIdByMobile(String mobile);

    /**
     * 根据用户ID获取用户信息
     */
    User getUserInfo(Long userId);
}
