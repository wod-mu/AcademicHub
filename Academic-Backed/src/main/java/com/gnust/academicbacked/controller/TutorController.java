package com.gnust.academicbacked.controller;

import com.gnust.academicbacked.pojo.dto.TeacherVerificationDTO;
import com.gnust.academicbacked.pojo.dto.TutorInfoDTO;
import com.gnust.academicbacked.pojo.dto.TutorPageInfoDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.entity.TeacherVerification;
import com.gnust.academicbacked.pojo.vo.TutorInfoVO;
import com.gnust.academicbacked.pojo.vo.TutorPageInfoVO;
import com.gnust.academicbacked.service.TutorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "家教模块", value = "家教相关接口")
public class TutorController {

    @Autowired
    private TutorService tutorService;

    //修改家教信息启用状态(2-有效/3-关闭)
    @PostMapping("/tutor/updateStatus")
    @ApiOperation(value = "修改家教信息启用状态", notes = "修改家教信息启用状态")
    public Result<TutorInfoVO> updateStatus(@RequestHeader(value = "Authorization") String token) {
        TutorInfoVO tutorInfoVO = tutorService.updateStatus(token);
        return Result.success("修改家教信息启用状态成功", tutorInfoVO);
    }

    //保存/更新家教信息
    @PostMapping("/tutor/save")
    @ApiOperation(value = "更新家教信息", notes = "保存家教信息")
    public Result<TutorInfoVO> saveTutor(@RequestBody @Valid TutorInfoDTO tutorInfoDTO, @RequestHeader(value = "Authorization") String token) {
        TutorInfoVO tutorInfoVO = tutorService.saveTutor(tutorInfoDTO, token);
        return Result.success("保存家教信息成功", tutorInfoVO);
    }

    //获取全部有效的家教信息
    @GetMapping("/tutor/enable/getAll")
    @ApiOperation(value = "获取全部有效的家教信息", notes = "获取全部有效的家教信息")
    public Result<List<TutorInfoVO>> getAllTutor() {
        List<TutorInfoVO> tutorInfoVOList = tutorService.getAllEnableTutor();
        return Result.success("获取全部有效的家教信息成功", tutorInfoVOList);
    }


    //认证家教用户信息
    @PostMapping("/tutor/verify")
    @ApiOperation(value = "认证家教用户信息", notes = "认证家教用户信息")
    public Result<TeacherVerification> verifyTutor(@RequestBody TeacherVerificationDTO teacherVerificationDTO, @RequestHeader(value = "Authorization") String token) {
        TeacherVerification teacherVerification = tutorService.verifyTutor(teacherVerificationDTO, token);
        return Result.success("认证家教用户信息成功", teacherVerification);
    }

    //上传家教用户认证信息照片
    @PostMapping("/tutor/upload")
    @ApiOperation(value = "上传家教用户认证信息照片", notes = "上传家教用户认证信息照片")
    public Result<String> uploadTutor(@RequestParam MultipartFile image, @RequestHeader(value = "Authorization") String token) {
        String url = tutorService.uploadTutor(image, token);
        return Result.success("上传家教用户认证信息照片成功", url);
    }

    //获取家教用户认证信息
    @GetMapping("/tutor/verify/get")
    @ApiOperation(value = "获取家教用户认证信息", notes = "获取家教用户认证信息")
    public Result<TeacherVerification> getTutorVerify(@RequestHeader(value = "Authorization") String token) {
        TeacherVerification teacherVerification = tutorService.getTutorVerify(token);
        return Result.success("获取家教用户认证信息成功", teacherVerification);
    }

    //分页+条件获取全部有效的家教信息
    @PostMapping("/tutor/enable/getAllByPage")
    @ApiOperation(value = "分页+条件获取全部有效的家教信息", notes = "分页+条件获取全部有效的家教信息")
    public Result<List<TutorPageInfoVO>> getAllTutorByPage(@RequestBody TutorPageInfoDTO tutorPageInfoDTO, @RequestHeader(value = "Authorization") String token) {
        log.info("参数分页获取家教信息:tutorPageInfoDTO:{}", tutorPageInfoDTO);
        List<TutorPageInfoVO> tutorPageInfoVOList = tutorService.getAllEnableTutorByPage(tutorPageInfoDTO, token);
        return Result.success("分页+条件获取全部有效的家教信息成功", tutorPageInfoVOList);
    }


    //查询指定id的家教详细信息
    @GetMapping("/tutor/detail/{id}")
    @ApiOperation(value = "查询指定id的家教详细信息", notes = "查询指定id的家教详细信息")
    public Result<TutorPageInfoVO> getTutorById(@PathVariable Integer id, @RequestHeader(value = "Authorization") String token) {
        TutorPageInfoVO tutorPageInfoVO = tutorService.getTutorById(id, token);
        return Result.success("查询指定id的家教详细信息成功", tutorPageInfoVO);
    }
}
