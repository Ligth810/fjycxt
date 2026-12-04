package com.fjycxt.basedata.utils;

import com.fjycxt.basedata.service.PredictCountForUtilService;
import com.fjycxt.common.core.utils.SpringUtils;

public class PredictCountUtil {

    private static final PredictCountForUtilService predictCountForUtilService = SpringUtils.getBean(PredictCountForUtilService.class);

    public static void insertPredictCount(String regionStr) {
        predictCountForUtilService.insertPredictCount(regionStr);
    }
}
