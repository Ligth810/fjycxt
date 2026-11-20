package com.fjycxt.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.user.pojo.entity.UserDo;
import com.fjycxt.user.pojo.dto.GetUserListDto;
import com.fjycxt.user.pojo.vo.GetUserListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<UserDo> {

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param page 分页参数
     * @param dto 查询参数
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserList(Page<GetUserListVo> page, GetUserListDto dto);

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param dto 查询参数
     * @return GetUserListVo
     */
    List<GetUserListVo> getUserList(@Param("dto") GetUserListDto dto);

    /**
     * @description 获取用户回收站列表
     * @author 黄家力
     * @date 2026/3/30 下午1:45
     * @param dto
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserRecycleList(Page<GetUserListVo> page, GetUserListDto dto);
}
