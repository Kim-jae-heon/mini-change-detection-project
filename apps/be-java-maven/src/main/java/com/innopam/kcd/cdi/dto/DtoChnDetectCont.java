package com.innopam.kcd.cdi.dto;

import java.util.List;

import com.innopam.kcd.cdi.entity.EntityChnDetectCont;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoChnDetectCont {

    private String chnDtctContId;
    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String mpqdNo;
    private String chnDtctId;
    private String chnDtctObjtId;
    private String chnDtctPolygon; // WKT 형식으로 저장
    private String chnDtctSqms;
    private String chnCd;
    private String chnDtctJson;
    private String chnDtctProb;
    private String bfClsCd;
    private String bfClsProb;
    private String afClsCd;
    private String afClsProb;
    private String pnus;
    private List<String> pnuList;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String delYn;
    //
    private String reqEpno;
    private String reqIp;

    public static DtoChnDetectCont fromEntity(EntityChnDetectCont entity) {
        DtoChnDetectCont dto = DtoChnDetectCont.builder()
                .chnDtctContId(entity.getChnDtctContId())
                .chnDtctMstId(entity.getChnDtctMstId())
                .cprsYr(entity.getCprsYr())
                .crtrYr(entity.getCrtrYr())
                .chnDtctSno(entity.getChnDtctSno())
                .mpqdNo(entity.getMpqdNo())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctObjtId(entity.getChnDtctObjtId())
                .chnDtctPolygon(entity.getChnDtctPolygon())
                .chnDtctSqms(entity.getChnDtctSqms())
                .chnCd(entity.getChnCd())
                .chnDtctJson(entity.getChnDtctJson())
                .chnDtctProb(entity.getChnDtctProb())
                .bfClsCd(entity.getBfClsCd())
                .bfClsProb(entity.getBfClsProb())
                .afClsCd(entity.getAfClsCd())
                .afClsProb(entity.getAfClsProb())
                .pnus(entity.getPnus())
                .pnuList(entity.getPnus() != null ? List.of(entity.getPnus().split(",")) : null)
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .delYn(entity.getDelYn())
                .reqEpno(entity.getReqEpno())
                .reqIp(entity.getReqIp())
                .build();
        return dto;
    }

    public static EntityChnDetectCont toEntity(DtoChnDetectCont dto) {
        return EntityChnDetectCont.builder()
                .chnDtctContId(dto.getChnDtctContId())
                .chnDtctMstId(dto.getChnDtctMstId())
                .cprsYr(dto.getCprsYr())
                .crtrYr(dto.getCrtrYr())
                .chnDtctSno(dto.getChnDtctSno())
                .mpqdNo(dto.getMpqdNo())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctObjtId(dto.getChnDtctObjtId())
                .chnDtctPolygon(dto.getChnDtctPolygon())
                .chnDtctSqms(dto.getChnDtctSqms())
                .chnCd(dto.getChnCd())
                .chnDtctJson(dto.getChnDtctJson())
                .chnDtctProb(dto.getChnDtctProb())
                .bfClsCd(dto.getBfClsCd())
                .bfClsProb(dto.getBfClsProb())
                .afClsCd(dto.getAfClsCd())
                .afClsProb(dto.getAfClsProb())
                .crtDt(dto.getCrtDt())
                .crtEpno(dto.getCrtEpno())
                .crtIp(dto.getCrtIp())
                .delYn(dto.getDelYn())
                .reqEpno(dto.getReqEpno())
                .reqIp(dto.getReqIp())
                .build();
    }

}
