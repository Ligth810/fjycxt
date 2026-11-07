package com.fjycxt.article.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.api.pojo.Vo.search.GetUserSearchVo;
import com.fjycxt.api.mapper.SearchMapper;
import com.fjycxt.api.pojo.Do.SearchDo;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/search")
@Tag(name = "搜索管理")
public class SearchController {

    @Autowired
    private SearchMapper searchMapper;

    @PostMapping("/deleteSearch")
    @Operation(summary = "删除搜索词")
    @Parameters({
            @Parameter(name = "id", description = "搜索词id", required = true)
    })
    public Result<Void> deleteSearch(@Valid @NotNull(message = "搜索词id不能为空") Long id) {
        searchMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/deleteSearchByIds")
    @Operation(summary = "删除菜单全部搜索词")
    @Parameters({
            @Parameter(name = "menu", description = "菜单", required = true)
    })
    public Result<Void> deleteSearchByIds(@Valid @NotBlank(message = "菜单不能为空") String menu) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId= (String) claims.get("id");
        searchMapper.delete(new LambdaQueryWrapper<SearchDo>()
                .eq(SearchDo::getUserId, userId)
                .eq(SearchDo::getMenu, menu));
        return Result.success("删除成功");
    }


    @PostMapping("/getMySearchList")
    @Operation(summary = "获取菜单用户搜索词列表")
    @Parameters({
            @Parameter(name = "menu", description = "菜单", required = true)
    })
    public Result<List<GetUserSearchVo>> getMySearchList(@Valid @NotBlank(message = "菜单不能为空") String menu) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId= (String) claims.get("id");
        return Result.success(searchMapper.getMySearchList(userId, menu));
    }
}
