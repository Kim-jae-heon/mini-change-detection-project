export const Code = {

    // ====================================================================================================

    ChnDetectExcnStep: {
        NONE: { code: 0, label: 'none' },
        READY: { code: 1, label: 'ready' },
        LOAD: { code: 2, label: 'load' },
        MPNG: { code: 3, label: 'mpng' },
        DONE: { code: 4, label: 'done' },
    } as const,

    RlxDetectExcnStep: {
        NONE: { code: 0, label: 'none' },
        JOIN: { code: 1, label: 'join' },
        SYNC: { code: 2, label: 'sync' },
        DONE: { code: 3, label: 'done' },
    } as const,

    // ====================================================================================================

    DetectionClassification: {
        ROAD:       { code: '010', en: "road",          ko: "도로" },
        BUILDING:   { code: '020', en: "building",      ko: "건물" },
        GREENHOUSE: { code: '030', en: "greenhouse",    ko: "비닐하우스" },
        FIELD:      { code: '040', en: "field",         ko: "논/밭" },
        ORCHARD:    { code: '050', en: "orchard",       ko: "과수원" },
        GRASS:      { code: '060', en: "grass",         ko: "초지" },
        FOREST:     { code: '070', en: "forest",        ko: "숲" },
        WATER:      { code: '080', en: "water",         ko: "물" },
        STONE:      { code: '090', en: "stone",         ko: "모래/자갈" },
        WASTE:      { code: '100', en: "waste",         ko: "적치물" },
        CONTAINER:  { code: '110', en: "container",     ko: "컨테이너" },
        LAND:       { code: '120', en: "land",          ko: "일반토지" },
        SOLAR:      { code: '130', en: "solar",         ko: "태양광" },
        TANK:       { code: '140', en: "tank",          ko: "물탱크" },
        NDC:        { code: '150', en: "NDC",           ko: "미분류" },
        ETC:        { code: '160', en: "etc",           ko: "기타" },
    } as const,

    getCodeEn(code: string): string {
        switch (code) {
            case this.DetectionClassification.ROAD.code:        return this.DetectionClassification.ROAD.en;
            case this.DetectionClassification.BUILDING.code:    return this.DetectionClassification.BUILDING.en;
            case this.DetectionClassification.GREENHOUSE.code:  return this.DetectionClassification.GREENHOUSE.en;
            case this.DetectionClassification.FIELD.code:       return this.DetectionClassification.FIELD.en;
            case this.DetectionClassification.ORCHARD.code:     return this.DetectionClassification.ORCHARD.en;
            case this.DetectionClassification.GRASS.code:       return this.DetectionClassification.GRASS.en;
            case this.DetectionClassification.FOREST.code:      return this.DetectionClassification.FOREST.en;
            case this.DetectionClassification.WATER.code:       return this.DetectionClassification.WATER.en;
            case this.DetectionClassification.STONE.code:       return this.DetectionClassification.STONE.en;
            case this.DetectionClassification.WASTE.code:       return this.DetectionClassification.WASTE.en;
            case this.DetectionClassification.CONTAINER.code:   return this.DetectionClassification.CONTAINER.en;
            case this.DetectionClassification.LAND.code:        return this.DetectionClassification.LAND.en;
            case this.DetectionClassification.SOLAR.code:       return this.DetectionClassification.SOLAR.en;
            case this.DetectionClassification.TANK.code:        return this.DetectionClassification.TANK.en;
            case this.DetectionClassification.NDC.code:         return this.DetectionClassification.NDC.en;
            case this.DetectionClassification.ETC.code:         return this.DetectionClassification.ETC.en;
            default: return 'Unknown';
        }
    },

    getCodeKo(code: string): string {
        switch (code) {
            case this.DetectionClassification.ROAD.code:        return this.DetectionClassification.ROAD.ko;
            case this.DetectionClassification.BUILDING.code:    return this.DetectionClassification.BUILDING.ko;
            case this.DetectionClassification.GREENHOUSE.code:  return this.DetectionClassification.GREENHOUSE.ko;
            case this.DetectionClassification.FIELD.code:       return this.DetectionClassification.FIELD.ko;
            case this.DetectionClassification.ORCHARD.code:     return this.DetectionClassification.ORCHARD.ko;
            case this.DetectionClassification.GRASS.code:       return this.DetectionClassification.GRASS.ko;
            case this.DetectionClassification.FOREST.code:      return this.DetectionClassification.FOREST.ko;
            case this.DetectionClassification.WATER.code:       return this.DetectionClassification.WATER.ko;
            case this.DetectionClassification.STONE.code:       return this.DetectionClassification.STONE.ko;
            case this.DetectionClassification.WASTE.code:       return this.DetectionClassification.WASTE.ko;
            case this.DetectionClassification.CONTAINER.code:   return this.DetectionClassification.CONTAINER.ko;
            case this.DetectionClassification.LAND.code:        return this.DetectionClassification.LAND.ko;
            case this.DetectionClassification.SOLAR.code:       return this.DetectionClassification.SOLAR.ko;
            case this.DetectionClassification.TANK.code:        return this.DetectionClassification.TANK.ko;
            case this.DetectionClassification.NDC.code:         return this.DetectionClassification.NDC.ko;
            case this.DetectionClassification.ETC.code:         return this.DetectionClassification.ETC.ko;
            default: return 'Unknown';
        }
    },

    // ====================================================================================================

};
