package com.innopam.kcd.cdi.mapper.postgres;


import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMast;
import com.innopam.kcd.cdi.entity.EntityAdmUpld;

@Mapper
public interface AdmMapper {
    int insertAdmPnuDetectMast(EntityAdmPnuDetectMast param);
    int insertAdmUpldList(List<EntityAdmUpld> list);
    int deleteAdmDetectMapping(EntityAdmPnuDetectMast param);
    int insertAdmDetectMapping(EntityAdmPnuDetectMast param);

    int insertAdmDetectMastExcn(com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn param);
    int deleteAdmDetectMastExcn(com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn param);

    List<EntityAdmUpld> selectAdmUpldList(java.util.Map<String, Object> params);
    List<String> selectOldAdmDtctMstIds(String reqEpno);
    List<EntityAdmPnuDetectMast> selectAdmPnuDetectMastList(String reqEpno);
    EntityAdmPnuDetectMast selectAdmPnuDetectMast(String admDtctMstId);
    List<java.util.Map<String, Object>> selectAdmDetectMappingList(EntityAdmPnuDetectMast param);
    int selectAdmDetectMappingListCount(EntityAdmPnuDetectMast param);
    List<com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn> selectAdmDetectMastExcnList(String admDtctMstId);
    int deleteAdmPnuDetectMast(String admDtctMstId);
    int deleteAdmUpldByMastId(String admDtctMstId);
    int deleteAdmDetectMappingByMastId(String admDtctMstId);
    int deleteAdmDetectMastExcnByMastId(String admDtctMstId);
}


