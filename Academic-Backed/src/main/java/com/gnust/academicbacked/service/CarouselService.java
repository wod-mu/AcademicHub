package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.dto.CarouselDTO;
import com.gnust.academicbacked.pojo.vo.CarouselVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CarouselService {
    CarouselVO addCarousel(CarouselDTO carouselDTO);

    List<CarouselVO> getCarouselList(int page, int size);

    CarouselVO deleteCarousel(Integer id);

    List<CarouselVO> getActiveCarouselList();

    List<CarouselVO> getCarouselListByCondition(int page, int size, Boolean isActive);


    CarouselVO updateCarousel(Integer id, CarouselDTO carouselDTO);

    String uploadImage(MultipartFile image);
}
