package com.gnust.academicbacked.controller;

import com.gnust.academicbacked.pojo.dto.DemandDTO;
import com.gnust.academicbacked.pojo.entity.Result;
import com.gnust.academicbacked.pojo.vo.DemandVO;
import com.gnust.academicbacked.service.DemandService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Api(tags = "需求管理")
public class DemandController {

    @Autowired
    private DemandService demandService;

    @PostMapping("/demand/publish")
    @ApiOperation(value = "发布需求")
    public Result<DemandVO> publishDemand(@RequestBody DemandDTO demandDTO, @RequestHeader(value = "Authorization") String token) {
        log.info("发布家教需求, demandDTO:{}", demandDTO);
        DemandVO demandVO = demandService.publishDemand(demandDTO, token);
        return Result.success("家教需求发布成功",demandVO);
    }

    @PostMapping("/demand/get")
    @ApiOperation(value = "获取家教需求")
    public Result<DemandVO> getDemand(@RequestHeader(value = "Authorization") String token) {
        log.info("获取家教需求");
        DemandVO demandVO = demandService.getDemand(token);
        return Result.success("家教需求获取成功",demandVO);
    }

}
