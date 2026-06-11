package com.gnust.academicbacked.service;

import com.gnust.academicbacked.pojo.dto.DemandDTO;
import com.gnust.academicbacked.pojo.vo.DemandVO;

public interface DemandService {
    DemandVO publishDemand(DemandDTO demandDTO, String token);

    DemandVO getDemand(String token);
}
