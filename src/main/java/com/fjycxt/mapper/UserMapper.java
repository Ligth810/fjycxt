package com.fjycxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.UserDo;
import com.fjycxt.pojo.Dto.user.GetUserListDto;
import com.fjycxt.pojo.Vo.user.GetUserListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<UserDo> {

    /**
     * @description 更新用户头像
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param avatarUrl 头像地址
     * @param id 用户id
     * @return void
     */
    @Update("update user set user_pic=#{avatarUrl},update_time=now() where id=#{id}")
    void updateAvatar(String avatarUrl,String id);

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param page 分页参数
     * @param dto 查询参数
     * @return GetUserListVo
     */
    IPage<GetUserListVo> getUserList(IPage<GetUserListVo> page, GetUserListDto dto);

    /**
     * @description 获取用户回收站列表
     * @author 黄家力
     * @date 2026/3/30 下午1:45
     * @param dto
     * @return GetUserListVo
     */
    IPage<GetUserListVo> getUserRecycleList(IPage<GetUserListVo> page, GetUserListDto dto);
}
