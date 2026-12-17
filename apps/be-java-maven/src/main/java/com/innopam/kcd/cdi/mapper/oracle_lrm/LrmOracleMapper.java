package com.innopam.kcd.cdi.mapper.oracle_lrm;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityLrmCont;

public interface LrmOracleMapper {

    List<EntityLrmCont> lrmContSelect(Map<String, Object> params);
    List<String>        lrmContSelectPnu(Map<String, Object> params);
    List<EntityLrmCont> lrmContSelectByPnuList(List<String> pnuList);

}
