package com.fjycxt.service;

import java.util.List;

public interface BaseRegionService {

    /**
     * @description 获取地区下拉
     * @author 黄家力
     * @date 2026/1/5 下午9:04
     * @param  province, city, county
     * @return List<String>
     */
    List<String> getDropdownData(String province, String city, String county);
}
