package com.innopam.kcd.cdi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoRequestShapeReader {
    private String path;
    private String filename;
    private String encoding; // 없을 경우 임의로 "MS949" 지정
    private String sourcePrj; // 없을 경우 파일로 찾고 못 찾으면 transform 안함
    private String targetPrj; // 없을 경우 transform 안함

    private String shapFilePath;
}
