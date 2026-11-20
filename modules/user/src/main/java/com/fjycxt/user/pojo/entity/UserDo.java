package com.fjycxt.user.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@TableName("user")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户表")
public class UserDo {

    @Schema(description = "用户id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "密码")
    private String password;
    @Schema(description = "性别")
    private Long sex;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "个人介绍")
    private String presentation;

    @Schema(description = "最后登录时间")
    private Date lastLoginTime;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "是否禁用，0为否，1为是")
    private Long disable;

    @Schema(description = "用户类型")
    private Long userTypeDm;

    @Schema(description = "用户类型名称")
    private String userTypeName;

    @Schema(description = "用户头像")
    private String userPic;

    @Schema(description = "生日")
    private String birthday;

    @Schema(description = "删除状态")
    private Long deleted;
}
