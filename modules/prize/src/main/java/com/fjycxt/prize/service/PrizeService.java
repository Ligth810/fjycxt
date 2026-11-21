package com.fjycxt.prize.service;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.prize.pojo.dto.AddPrizeDto;

/**
 * 商品表(Product)表服务接口
 *
 * @author 黄家力
 * @since 2026-11-22 01:24:28
 */
public interface PrizeService {

    /**
     * @description 添加奖品
     * @author 黄家力
     * @date 2026/11/22 01:39
     * @param dto
     * @return
     */
    Result<String> addPrize(AddPrizeDto dto);

}
