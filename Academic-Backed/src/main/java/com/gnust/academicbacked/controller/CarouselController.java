package com.gnust.academicbacked.controller;

import com.gnust.academicbacked.pojo.dto.CarouselDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.vo.CarouselVO;
import com.gnust.academicbacked.service.CarouselService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@Api(tags = "轮播图接口", description = "轮播图对象的相关接口")
public class CarouselController {

    @Autowired
    private CarouselService carouselService;

    //上传图片到云端
    @PostMapping("admin/carousel/uploadImage")
    @ApiOperation(value = "上传图片到云端", notes = "仅用于管理员端,上传图片到云端",
            response = CarouselVO.class, httpMethod = "POST")
    public Result<String> uploadImage(@ApiParam(value = "选择文件",required = true) @RequestParam(value = "imageFile") MultipartFile image) {
        return Result.success("图片上传成功", carouselService.uploadImage(image));
    }

    @PostMapping("admin/carousel/addCarousel")
    @ApiOperation(value = "添加轮播图", notes = "仅用于管理员端,添加一张新轮播图",
            response = CarouselVO.class, httpMethod = "POST")
    public Result<CarouselVO> addCarousel(@RequestParam(value = "imageFile", required = true) String image, @RequestParam("title") String title,
                                          @RequestParam(value = "jumpType", defaultValue = "1") Integer jumpType,
                                          @RequestParam(value = "targetUrl", defaultValue = "http://localhost:8080/doc.html") String targetUrl,
                                          @RequestParam(value = "displayOrder") Integer displayOrder,
                                          @RequestParam(value = "isActive", defaultValue = "true") Boolean isActive) {
        // 封装传输对象
        CarouselDTO carouselDTO = new CarouselDTO();
        carouselDTO.setImageUrl(image);
        carouselDTO.setTitle(title);
        carouselDTO.setJumpType(jumpType);
        carouselDTO.setTargetUrl(targetUrl);
        carouselDTO.setDisplayOrder(displayOrder);
        carouselDTO.setIsActive(isActive);
        return Result.success("轮播图添加成功", carouselService.addCarousel(carouselDTO));
    }

    // 获取全部轮播图列表
    @GetMapping("admin/carousel/getCarouselList")
    @ApiOperation(value = "分页获取轮播图列表", notes = "仅用于管理员端,获取轮播图列表",
            response = CarouselVO.class, httpMethod = "GET")
    public Result<List<CarouselVO>> getCarouselList(@RequestParam(value = "page", defaultValue = "1") int page,
                                                    @RequestParam(value = "size", defaultValue = "10") int size) {
        return Result.success("获取轮播图列表成功", carouselService.getCarouselList(page, size));
    }

    // 条件获取轮播图列表
    @GetMapping("admin/carousel/getCarouselListByCondition")
    @ApiOperation(value = "条件分页获取轮播图列表", notes = "仅用于管理员端,根据条件获取轮播图列表",
            response = CarouselVO.class, httpMethod = "GET")
    public Result<List<CarouselVO>> getCarouselListByCondition(@RequestParam(value = "page", defaultValue = "1") int page,
                                                               @RequestParam(value = "size", defaultValue = "10") int size,
                                                               @RequestParam(value = "isActive", defaultValue = "true") Boolean isActive) {
        return Result.success("获取轮播图列表成功", carouselService.getCarouselListByCondition(page, size, isActive));
    }

    // 获取启用的轮播图列表
    @GetMapping("carousel/getActiveCarouselList")
    @ApiOperation(value = "获取启用的轮播图列表", notes = "用于小程序端,获取启用的轮播图列表",
            response = CarouselVO.class, httpMethod = "GET")
    public Result<List<CarouselVO>> getActiveCarouselList() {
        return Result.success("获取启用的轮播图列表成功", carouselService.getActiveCarouselList());
    }

    // 删除轮播图
    @DeleteMapping("admin/carousel/deleteCarousel/{id}")
    @ApiOperation(value = "删除轮播图", notes = "仅用于管理员端,删除指定id的轮播图",
            response = CarouselVO.class, httpMethod = "DELETE")
    public Result<CarouselVO> deleteCarousel(@PathVariable("id") Integer id) {
        return Result.success("轮播图删除成功", carouselService.deleteCarousel(id));
    }

    // 修改轮播图信息
    @PostMapping("admin/carousel/updateCarousel/{id}")
    @ApiOperation(value = "修改轮播图信息", notes = "仅用于管理员端,修改指定id的轮播图信息",
            response = CarouselVO.class, httpMethod = "POST")
    public Result<CarouselVO> updateCarousel(@PathVariable("id") Integer id, @RequestParam("title") String title,
                                             @RequestPart(value = "imageFile", required = true) MultipartFile image,
                                             @RequestParam(value = "jumpType", defaultValue = "1") Integer jumpType,
                                             @RequestParam(value = "targetUrl", defaultValue = "http://localhost:8080/doc.html") String targetUrl,
                                             @RequestParam(value = "displayOrder") Integer displayOrder,
                                             @RequestParam(value = "isActive", defaultValue = "true") Boolean isActive) {
        // 封装传输对象
        CarouselDTO carouselDTO = new CarouselDTO();
        carouselDTO.setTitle(title);
        carouselDTO.setImageFile(image);
        carouselDTO.setJumpType(jumpType);
        carouselDTO.setTargetUrl(targetUrl);
        carouselDTO.setDisplayOrder(displayOrder);
        carouselDTO.setIsActive(isActive);

        return Result.success("轮播图修改成功", carouselService.updateCarousel(id, carouselDTO));
    }

}