package com.fjycxt.article.service.impl;

import com.fjycxt.api.pojo.dto.search.SearchDto;
import com.fjycxt.api.service.SearchApiService;
import com.fjycxt.article.entity.SearchDo;
import com.fjycxt.article.mapper.SearchMapper;
import com.fjycxt.common.core.utils.BeanCopyUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SearchServiceImpl implements SearchApiService {

    @Resource
    private SearchMapper searchMapper;

    @Override
    public List<String> getMySearchKeywords(Long userId, String menu) {
        return searchMapper.getMySearchKeywords(userId, menu);
    }

    @Override
    public void saveSearchKeyword(SearchDto searchDto) {
        SearchDo searchDo = new SearchDo();
        BeanCopyUtils.copy(searchDto, searchDo);
        searchMapper.insert(searchDo);
    }
}
