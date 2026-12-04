package com.fjycxt.basedata.utils;

import com.fjycxt.basedata.service.PredictCountService;
import com.fjycxt.common.core.utils.SpringUtils;

public class PredictCountUtil {

    private static final PredictCountService predictCountService = SpringUtils.getBean(PredictCountService.class);

    public static void insertPredictCount(String regionStr) {
        predictCountService.insertPredictCount(regionStr);
    }
}
