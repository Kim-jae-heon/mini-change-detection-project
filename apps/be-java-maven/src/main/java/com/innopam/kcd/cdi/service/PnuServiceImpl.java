package com.innopam.kcd.cdi.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;
import com.innopam.kcd.cdi.mapper.postgres.ChnMapper;
import com.innopam.kcd.cdi.mapper.postgres.PnuMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class PnuServiceImpl implements PnuService {

    private final ChnMapper chnMapper;
    private final PnuMapper pnuMapper;

    // ====================================================================================================
    // ====================================================================================================

    // ====================================================================================================
    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    @Override
    public List<EntityPnuDetectMpng> pnuDetectMpngSelectByUuidObjtId(String chnDtctId, String chnDtctObjtId) {
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        params.put("chnDtctObjtId", chnDtctObjtId);
        List<EntityPnuDetectMpng> entities = pnuMapper.pnuDetectMpngSelect(params);
        return entities;
    }

    // ====================================================================================================
    // ====================================================================================================

}
