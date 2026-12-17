package com.innopam.kcd.cdi.mapper.kamcocds;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface KamcoCdsMapper {
    List<Map<String, Object>> selectGeoUidsBySlUid(String slUid);

    int insertTbPnuBatch(List<Map<String, Object>> list);

    int updateTbMapSheetAnalDataInferenceGeomAssetBatch(List<String> resultUids);

    int upsertPipelineStatus(Map<String, Object> params);

    int updatePipelineStatusColumn(Map<String, Object> params);

    int updatePipelineStatusError(Map<String, Object> params);
}
