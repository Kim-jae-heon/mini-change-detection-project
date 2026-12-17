package com.innopam.kcd.cdi.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMast;
import com.innopam.kcd.cdi.entity.EntityAdmUpld;
import com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn;

@Service
public interface AdmService {

    String registPnuFromOracle(EntityAdmPnuDetectMast mastParam) throws Exception;

    List<EntityAdmUpld> getUploadList(String admDtctMstId);

    void runDetection(EntityAdmPnuDetectMast param);

    List<Map<String, Object>> getDetectionResult(EntityAdmPnuDetectMast param);
    Map<String, Object> getDetectionResult(EntityAdmPnuDetectMast param, int page, int size);

    byte[] downloadResultExcel(String admDtctMstId) throws Exception;

    List<EntityAdmPnuDetectMast> getAdmDetectMastList(String reqEpno);

    List<EntityAdmDetectMastExcn> getAdmDetectMastExcnList(String admDtctMstId);
    void deleteAdmDetectMast(String admDtctMstId);
}
