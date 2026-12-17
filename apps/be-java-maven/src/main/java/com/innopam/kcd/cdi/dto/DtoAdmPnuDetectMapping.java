package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMapping;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoAdmPnuDetectMapping {
    private String admPnuDtctId;
    private String admDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctMstId;
    private String chnDtctContId;
    private String mpqdNo;
    private String chnDtctId;
    private String chnDtctObjtId;
    private String lrmSyncYmd;
    private String pnu;
    private String pnuSqms;
    private String pnuDtctSqms;
    private String chnDtctSqms;
    private String chnCd;
    private String chnDtctProb;
    private String bfClsCd;
    private String bfClsProb;
    private String afClsCd;
    private String afClsProb;
    private String crtDt;

    public static DtoAdmPnuDetectMapping fromEntity(EntityAdmPnuDetectMapping entity) {
        DtoAdmPnuDetectMapping dto = DtoAdmPnuDetectMapping.builder()
                .admPnuDtctId(entity.getAdmPnuDtctId())
                .admDtctMstId(entity.getAdmDtctMstId())
                .cprsYr(entity.getCprsYr())
                .crtrYr(entity.getCrtrYr())
                .chnDtctSno(entity.getChnDtctSno())
                .chnDtctMstId(entity.getChnDtctMstId())
                .chnDtctContId(entity.getChnDtctContId())
                .mpqdNo(entity.getMpqdNo())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctObjtId(entity.getChnDtctObjtId())
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .pnu(entity.getPnu())
                .pnuSqms(entity.getPnuSqms())
                .pnuDtctSqms(entity.getPnuDtctSqms())
                .chnDtctSqms(entity.getChnDtctSqms())
                .chnCd(entity.getChnCd())
                .chnDtctProb(entity.getChnDtctProb())
                .bfClsCd(entity.getBfClsCd())
                .bfClsProb(entity.getBfClsProb())
                .afClsCd(entity.getAfClsCd())
                .afClsProb(entity.getAfClsProb())
                .crtDt(entity.getCrtDt())
                .build();
        return dto;
    }

    public static EntityAdmPnuDetectMapping toEntity(DtoAdmPnuDetectMapping dto) {
        EntityAdmPnuDetectMapping entity = EntityAdmPnuDetectMapping.builder()
                .admPnuDtctId(dto.getAdmPnuDtctId())
                .admDtctMstId(dto.getAdmDtctMstId())
                .cprsYr(dto.getCprsYr())
                .crtrYr(dto.getCrtrYr())
                .chnDtctSno(dto.getChnDtctSno())
                .chnDtctMstId(dto.getChnDtctMstId())
                .chnDtctContId(dto.getChnDtctContId())
                .mpqdNo(dto.getMpqdNo())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctObjtId(dto.getChnDtctObjtId())
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .pnu(dto.getPnu())
                .pnuSqms(dto.getPnuSqms())
                .pnuDtctSqms(dto.getPnuDtctSqms())
                .chnDtctSqms(dto.getChnDtctSqms())
                .chnCd(dto.getChnCd())
                .chnDtctProb(dto.getChnDtctProb())
                .bfClsCd(dto.getBfClsCd())
                .bfClsProb(dto.getBfClsProb())
                .afClsCd(dto.getAfClsCd())
                .afClsProb(dto.getAfClsProb())
                .crtDt(dto.getCrtDt())
                .build();
        return entity;
    }

}
