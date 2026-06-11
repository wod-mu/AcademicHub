package com.gnust.academicbacked.controller;


import com.gnust.academicbacked.pojo.dto.SubjectDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.vo.SubjectVO;
import com.gnust.academicbacked.service.SubjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "科目接口", description = "科目管理相关接口")
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    // 按json层级获取全部科目信息列表
    @GetMapping("/subject/getSubjectList")
    @ApiOperation(value = "获取全部科目信息列表", notes = "用于管理员端,获取全部科目信息列表",
            response = SubjectVO.class, httpMethod = "GET")
    public Result<List<SubjectVO>> getSubjectList() {
        return Result.success("获取全部科目信息列表成功", subjectService.getSubjectList());
    }


    // 分页获取全部父级科目信息


    // 根据父级名称分页获取全部子科目信息


    // 根据id查询科目信息


    // 新增科目信息
    @PostMapping("admin/subject/addSubject")
    @ApiOperation(value = "新增科目信息", notes = "用于管理员端,新增科目信息",
            response = SubjectVO.class, httpMethod = "POST")
    public Result<SubjectVO> addSubject(@RequestBody @Valid SubjectDTO subjectDTO) {
        return Result.success("新增科目信息成功", subjectService.addSubject(subjectDTO));
    }


    // 修改科目信息
    @PostMapping("admin/subject/updateSubject/{id}")
    @ApiOperation(value = "修改科目信息", notes = "用于管理员端,修改指定id的科目信息",
            response = SubjectVO.class, httpMethod = "POST")
    public Result<SubjectVO> updateSubject(@PathVariable("id") Integer id,
                                           @RequestParam(value = "name", defaultValue = "高中奥数") String name,
                                           @RequestParam(value = "parentId", defaultValue = "4") Integer parentId,
                                           @RequestParam(value = "sortOrder", defaultValue = "1") Integer sortOrder) {
        SubjectDTO subjectDTO = new SubjectDTO();
        subjectDTO.setName(name);
        subjectDTO.setParentId(parentId);
        subjectDTO.setSortOrder(sortOrder);
        System.out.println(subjectDTO);

        return Result.success("修改科目信息成功", subjectService.updateSubject(id, subjectDTO));
    }


    // 删除科目信息
    @DeleteMapping("admin/subject/deleteSubject/{id}")
    @ApiOperation(value = "删除科目信息", notes = "用于管理员端,删除指定id的科目信息",
            response = SubjectVO.class, httpMethod = "DELETE")
    public Result<SubjectVO> deleteSubject(@PathVariable("id") Integer id) {
        return Result.success("科目信息删除成功", subjectService.deleteSubject(id));
    }

}
