package com.fjycxt.prize.service.impl;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.prize.mapper.PrizeMapper;
import com.fjycxt.prize.pojo.dto.AddPrizeDto;
import com.fjycxt.prize.service.PrizeService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品表(Product)表服务实现类
 *
 * @author 黄家力
 * @since 2026-11-22 01:24:28
 */
@Service("productService")
@Transactional
public class PrizeServiceImpl implements PrizeService {

    @Resource
    private PrizeMapper prizeMapper;

    @Override
    public Result<String> addPrize(AddPrizeDto dto) {
        return null;
    }
}
