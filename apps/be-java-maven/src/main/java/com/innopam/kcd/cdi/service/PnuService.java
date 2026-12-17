package com.innopam.kcd.cdi.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;

@Service
public interface PnuService {

    List<EntityPnuDetectMpng>  pnuDetectMpngSelectByUuidObjtId(String chnDtctId, String chnDtctObjtId);

}
