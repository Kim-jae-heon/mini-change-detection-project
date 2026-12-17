package com.innopam.kcd.cdi.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.entity.EntityApiLog;
import com.innopam.kcd.cdi.mapper.postgres.ApiMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class ApiService {

    private final ApiMapper apiMapper;
    private final ChnDetectConfig chnDetectConfig;

    public int apiLogInsert(String apiId, String apiPth, String apiParm, String errCd, String errMsg, String crtEpno, String crtIp) {
        if (crtEpno == null) { crtEpno = chnDetectConfig.getSystemEpno(); }
        if (crtIp == null) { crtIp = chnDetectConfig.getSystemIp(); }
        return apiMapper.apiLogInsert(
            EntityApiLog.builder()
                .apiId(apiId)
                .apiPth(apiPth)
                .apiParm(apiParm)
                .errCd(errCd)
                .errMsg(errMsg)
                .crtEpno(crtEpno)
                .crtIp(crtIp)
                .build()
        );
    }
}
