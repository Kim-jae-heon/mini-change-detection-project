package com.innopam.kcd.cdi.config;

import java.io.File;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.innopam.appmain.PackageConfig;
import com.innopam.common.helper.FileHelper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Configuration
@Getter
public class ChnDetectConfig {

    // ====================================================================================================

    public static final String TABLENAME_LRM_CONT = "lrm_cont_partition";
    public static final String TABLENAME_CHN_DETECT_CONT = "tb_cdi_chn_dtct_cont_partition";
    public static final String TABLENAME_PNU_DETECT_MPNG = "tb_cdi_pnu_dtct_mpng_partition";
    public static final String TMP_DIRECTORY = "/tmp";
    public static final String CHN_DETECT_RESULT_DIRECTORY = "/kamco-nfs/dataset/export";
    public static final String GEOSERVER_CHN_DETECT_LAYERS_DIRECTORY = "/kamco-nfs/geoserver/chn-detect-layers";

    public final String tableNameLrmCont = TABLENAME_LRM_CONT;
    public final String tableNameChnDetectCont = TABLENAME_CHN_DETECT_CONT;
    public final String tableNamePnuDetectMpng = TABLENAME_PNU_DETECT_MPNG;

    private final PackageConfig packageConfig;

    // ====================================================================================================

    @Value("${app.config.sys-root}")
    private String sysRootPath;

    @Value("${cdi.system.ip:172.16.4.56}")
    private String systemIp;

    @Value("${cdi.system.epno:SYSTEM}")
    private String systemEpno;

    public String getSysRoot() {
        if (packageConfig.isDev()) {
            return sysRootPath;
        }
        return "/";
    }

    public String getTmpRoot() {
        return FileHelper.Normalize(getSysRoot() + TMP_DIRECTORY);
    }

    public String getSqlRoot() {
        if (packageConfig.isDev()) {
            return FileHelper.Normalize("src/../sql");
        }
        return FileHelper.Normalize("/app/sql");
    }

    public String getSysChnDetectResults() {
        return FileHelper.Normalize(getSysRoot() + CHN_DETECT_RESULT_DIRECTORY);
    }

    public String getSysGeoServerChnDetectLayersRoot() {
        return FileHelper.Normalize(getSysRoot() + GEOSERVER_CHN_DETECT_LAYERS_DIRECTORY);
    }

    // ====================================================================================================

    public String getAppPath(String pathNm) {
        int idx = pathNm.lastIndexOf(getSysRoot());
        if (idx < 0) {
            return pathNm;
        }
        return FileHelper.Normalize(pathNm.substring(idx + getSysRoot().length()));
    }

    public String getSysPath(String pathNm) {
        String sysRoot = getSysRoot();
        if (pathNm.startsWith(sysRoot)) {
            return pathNm;
        }
        return FileHelper.Normalize(sysRoot + File.separator + pathNm);
    }

    // ====================================================================================================

    public String getDockerNameForGdal() {
        // return "immopam/ghcr.io/osgeo/gdal:3.10-alpine-small";
        return "ghcr.io/osgeo/gdal:3.10-alpine-small";
    }
    // ====================================================================================================

}
