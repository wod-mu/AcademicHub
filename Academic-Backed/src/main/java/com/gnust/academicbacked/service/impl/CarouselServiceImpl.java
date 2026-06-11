package com.gnust.academicbacked.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gnust.academicbacked.mapper.CarouselMapper;
import com.gnust.academicbacked.pojo.dto.CarouselDTO;
import com.gnust.academicbacked.pojo.entity.Carousel;
import com.gnust.academicbacked.pojo.vo.CarouselVO;
import com.gnust.academicbacked.service.CarouselService;
import com.gnust.academicbacked.utils.OssUtil;
import com.gnust.academicbacked.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Slf4j
@Service
public class CarouselServiceImpl implements CarouselService {

    private final OssUtil ossUtil;
    private final RedisUtil redisUtil;
    private final CarouselMapper carouselMapper;

    // 缓存key
    private static final String CAROUSEL_CACHE_PREFIX = "carousel:";
    // 激活的轮播图key
    private static final String ACTIVE_CAROUSELS_KEY = "carousels:active";
    // 缓存过期时间(小时)
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Autowired
    public CarouselServiceImpl(OssUtil ossUtil, RedisUtil redisUtil, CarouselMapper carouselMapper) {
        this.ossUtil = ossUtil;
        this.redisUtil = redisUtil;
        this.carouselMapper = carouselMapper;
    }

    @Override
    public String uploadImage(MultipartFile image) {
        if(image == null) {
            throw new RuntimeException("上传的图片不能为空");
        }
        return ossUtil.uploadImage(image, "carousel");
    }

    @Override
    @Transactional
    public CarouselVO addCarousel(CarouselDTO carouselDTO) {

        try {

            // 将轮播图上传到OSS 获取到上传地址
            //String uploadUrl = ossUtil.uploadImage(carouselDTO.getImageFile(), "carousel");

            // 创建实体
            Carousel carousel = getCarousel(carouselDTO);

            // 将上传地址保存到数据库
            carouselMapper.insert(carousel);

            // 将信息存到redis缓存
            //cacheCarousel(carousel);

            // 返回CarouselVO对象
            CarouselVO carouselVO = new CarouselVO();
            // 拷贝对象carousel到carouselVO
            BeanUtils.copyProperties(carousel, carouselVO);

            log.info("创建轮播图成功,carouselVO:{}", carouselVO);
            return carouselVO;
        } catch (Exception e) {
            log.error("添加轮播图失败", e);
            throw new RuntimeException("添加轮播图失败");
        }
    }

    private Carousel getCarousel(CarouselDTO carouselDTO) {
        Carousel carousel = new Carousel();
        carousel.setTitle(carouselDTO.getTitle());
        carousel.setImageUrl(carouselDTO.getImageUrl());
        carousel.setJumpTypeEnum(carouselDTO.getJumpTypeEnum());
        carousel.setTargetUrl(carouselDTO.getTargetUrl());
        carousel.setDisplayOrder(carouselDTO.getDisplayOrder());
        carousel.setIsActive(carouselDTO.getIsActive());
        carousel.setCreatedAt(new Date());
        carousel.setUpdatedAt(new Date());
        return carousel;
    }

    @Override
    @Transactional
    public List<CarouselVO> getCarouselList(int page, int size) {
        try {
            Page<Carousel> pageInfo = new Page<>(page, size);
            // 1. 构建查询条件：按显示顺序排序
            LambdaQueryWrapper<Carousel> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(Carousel::getDisplayOrder);

            // 2. 执行数据库查询
            //List<Carousel> carousels = carouselMapper.selectList(queryWrapper);
            Page<Carousel> carousels = carouselMapper.selectPage(pageInfo, queryWrapper);

            // 3. 将实体列表转换为视图对象列表
            return carousels.getRecords().stream().map(carousel -> {
                CarouselVO carouselVO = new CarouselVO();
                BeanUtils.copyProperties(carousel, carouselVO);
                return carouselVO;
            }).collect(Collectors.toList());

        } catch (Exception e) {
            // 4. 异常处理
            log.error("获取轮播图列表失败", e);
            throw new RuntimeException("获取轮播图列表失败");
        }
    }

    @Override
    @Transactional
    public CarouselVO deleteCarousel(Integer id) {
        try {
            // 延迟双删
            Carousel carousel = carouselMapper.selectById(id);
            if (carousel == null) {
                throw new RuntimeException("id为" + id + "的轮播图不存在");
            }
            redisUtil.delete(CAROUSEL_CACHE_PREFIX + id);
            carouselMapper.deleteById(id);
            CarouselVO carouselVO = new CarouselVO();
            BeanUtils.copyProperties(carousel, carouselVO);
            redisUtil.delete(CAROUSEL_CACHE_PREFIX + id);
            return carouselVO;
        } catch (Exception e) {
            log.error("删除轮播图失败", e);
            throw new RuntimeException("删除轮播图失败");
        }
    }

    @Override
    @Transactional
    public List<CarouselVO> getActiveCarouselList() {
        try {
            // 从数据库中获取启用的轮播图列表 并按displayOrder排序
            LambdaQueryWrapper<Carousel> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Carousel::getIsActive, true);
            queryWrapper.orderByAsc(Carousel::getDisplayOrder);
            List<Carousel> carousels = carouselMapper.selectList(queryWrapper);
            // 将实体列表转换为视图对象列表
            return carousels.stream().map(carousel -> {
                CarouselVO carouselVO = new CarouselVO();
                BeanUtils.copyProperties(carousel, carouselVO);
                return carouselVO;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取启用的轮播图列表失败", e);
            throw new RuntimeException("获取启用的轮播图列表失败");
        }
    }

    @Override
    @Transactional
    public List<CarouselVO> getCarouselListByCondition(int page, int size, Boolean isActive) {
        try {
            // 1. 构建查询条件：按显示顺序排序
            LambdaQueryWrapper<Carousel> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Carousel::getIsActive, isActive);
            queryWrapper.orderByAsc(Carousel::getDisplayOrder);
            // 2. 执行数据库查询
            Page<Carousel> pageInfo = new Page<>(page, size);
            Page<Carousel> carousels = carouselMapper.selectPage(pageInfo, queryWrapper);
            // 3. 将实体列表转换为视图对象列表
            return carousels.getRecords().stream().map(carousel -> {
                CarouselVO carouselVO = new CarouselVO();
                BeanUtils.copyProperties(carousel, carouselVO);
                return carouselVO;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取轮播图列表失败", e);
            throw new RuntimeException("获取轮播图列表失败");
        }
    }

    @Override
    @Transactional
    public CarouselVO updateCarousel(Integer id, CarouselDTO carouselDTO) {
        try {
            // 从数据库获取id的轮播图
            Carousel carousel = carouselMapper.selectById(id);

            if (carousel == null) {
                throw new RuntimeException("id为" + id + "的轮播图不存在");
            }
            // 将图片存到OSS
            String imageUrl = ossUtil.uploadImage(carouselDTO.getImageFile(), "carousel");
            BeanUtils.copyProperties(carouselDTO, carousel);
            carousel.setImageUrl(imageUrl);
            carousel.setUpdatedAt(new Date());
            carouselMapper.updateById(carousel);
            // 返回VO对象
            CarouselVO carouselVO = new CarouselVO();
            BeanUtils.copyProperties(carousel, carouselVO);
            return carouselVO;
        } catch (Exception e) {
            log.error("更新轮播图失败", e);
            throw new RuntimeException("更新轮播图失败");
        }
    }

    // 添加时,按是否启用 缓存轮播图信息
    private void cacheCarousel(Carousel carousel) {
        // 缓存单个轮播图详情
        String cacheKey = CAROUSEL_CACHE_PREFIX + carousel.getId();
        redisUtil.setCacheObject(cacheKey, carousel, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

        // 如果是启用的轮播图，添加到活跃列表
        if (carousel.getIsActive()) {
            // 使用ZSet存储，按displayOrder排序
            redisUtil.addToZSet(ACTIVE_CAROUSELS_KEY, carousel.getId(), carousel.getDisplayOrder());
            // 设置活跃列表的过期时间
            redisUtil.expire(ACTIVE_CAROUSELS_KEY, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        }
    }
}
