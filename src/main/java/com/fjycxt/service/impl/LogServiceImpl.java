package com.fjycxt.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.mapper.LogMapper;
import com.fjycxt.pojo.Dto.log.GetLogPageListDto;
import com.fjycxt.pojo.Vo.log.GetLogPageListVo;
import com.fjycxt.pojo.Vo.log.MostPopularAreaVO;
import com.fjycxt.service.LogService;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class LogServiceImpl implements LogService{

    @Resource
    private LogMapper logMapper;

    @Override
    public IPage<GetLogPageListVo> getLogPageList(GetLogPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer userTypeDm = (Integer) claims.get("userTypeDm");
        String username = (String) claims.get("username");
        IPage<GetLogPageListVo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return logMapper.getLogPageList(page, dto, username, Long.valueOf(userTypeDm));
    }

    @Override
    public List<MostPopularAreaVO> getMostPopularArea() {
        return logMapper.getMostPopularArea();
    }

    @Override
    public Integer getPredictCount() {
        return logMapper.getPredictCount();
    }
}
