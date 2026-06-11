package com.gnust.academicbacked.service.impl;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gnust.academicbacked.mapper.UserMapper;
import com.gnust.academicbacked.pojo.dto.UserDTO;
import com.gnust.academicbacked.pojo.entity.User;
import com.gnust.academicbacked.pojo.enums.UserType;
import com.gnust.academicbacked.pojo.vo.UserVO;
import com.gnust.academicbacked.service.UserService;
import com.gnust.academicbacked.utils.JwtUtil;
import com.gnust.academicbacked.utils.OssUtil;
import com.gnust.academicbacked.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private OssUtil ossUtil;

    @Override
    public UserVO login(String phone) {
        //查询用户是否存在,如果存在则登录,否则注册为新用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            log.info("用户不存在,开始注册新用户");
            //注册新用户
            user = new User();
            user.setPhone(phone);
            user.setUserType(UserType.PARENT);
            user.setNickname(phone);
            user.setAvatarUrl(null);
            user.setGender(0);
            user.setDescription("这个人很神秘,什么都没有留下~");
            user.setStatus(1);
            user.setCreatedTime(new Date());
            user.setUpdatedTime(new Date());
            userMapper.insert(user);
            log.info("注册新用户成功");
        }

        // 给一个登录token
        String token = jwtUtil.generateToken(phone, String.valueOf(user.getUserType()));

        // 同步token到缓存
        redisUtil.setCacheObject("token:"+token, token,7, TimeUnit.DAYS);

        //将user封装成vo对象
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setToken(token);
        return userVO;
    }

    @Override
    public UserVO logout(String token) {

        // 判断用户是否登录,redis中是否存在token
        if (redisUtil.getCacheObject("token:"+token) != null) {
            //查询用户
            String phone = jwtUtil.getMobileFromToken(token);
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", phone);
            User user = userMapper.selectOne(queryWrapper);

            // 删除token
            redisUtil.delete("token:"+token);
            log.info("用户退出登录成功");
            //将user封装成vo对象
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            return userVO;
        }
        return null;
    }

    @Override
    public String updateAvatar(MultipartFile avatarImage, String token) {
        //获取用户id
        String phone = jwtUtil.getMobileFromToken(token);
        //根据用户phone查询用户信息
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        //将头像上传到OSS
        String avatarUrl = ossUtil.uploadImage(avatarImage, "avatar");
        //更新用户头像
        user.setAvatarUrl(avatarUrl);
        user.setUpdatedTime(new Date());
        userMapper.updateById(user);
        return avatarUrl;
    }

    @Override
    public UserVO update( String nickname, Integer gender, UserType userType, String description, String token) {
        // 获取用户phone
        String phone = jwtUtil.getMobileFromToken(token);
        // 根据用户phone查询用户信息
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        // 更新用户信息
        //user.setAvatarUrl(ossUtil.uploadImage(avatarImage, "avatar"));
        user.setNickname(nickname);
        user.setGender(gender);
        user.setUserType(userType);
        user.setDescription(description);
        user.setUpdatedTime(new Date());
        userMapper.updateById(user);
        //将user封装成vo对象
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public UserVO verifyToken(String token) {
        //获取用户手机号
        String phone = jwtUtil.getMobileFromToken(token);
        //查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        if(user==null){
            return null;
        }
        //验证token是否过期
        if (jwtUtil.isTokenExpired(token)){
            // 判断用户是否登录,redis中是否存在token
            if (redisUtil.getCacheObject("token:"+token) != null) {
                // 同步删除缓存token
                redisUtil.delete("token:"+token);
            }
            return null;
        }else{
            //刷新token
            String newToken = jwtUtil.generateRefreshToken(phone);
            // 同步token到缓存
            redisUtil.setCacheObject("token:"+newToken, newToken,7, TimeUnit.DAYS);
            //删除原来的token
            redisUtil.delete("token:"+token);
            //将user封装成vo对象
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            userVO.setToken(newToken);
            return userVO;
        }
    }

    @Override
    public Long getUserIdByMobile(String mobile) {
        //根据手机号查询用户id
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", mobile);
        User user = userMapper.selectOne(queryWrapper);
        return user.getId();
    }

    @Override
    public User getUserInfo(Long userId) {
        //根据用户id查询用户信息
        return userMapper.selectById(userId);
    }
}
