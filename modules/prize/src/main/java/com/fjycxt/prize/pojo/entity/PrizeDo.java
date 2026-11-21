package com.fjycxt.prize.pojo.entity;

import java.util.Date;

import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "product" )
@Schema(description = "商品表")
public class PrizeDo implements Serializable {

    private static final long serialVersionUID = -96493890022433725L;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID",name="id",implementation = Long.class)
    @TableId
    private Long id;
    /**
     * 商品名称
     */
    @Schema(description = "商品名称",name="name",implementation = String.class)
    private String name;
    /**
     * 商品描述
     */
    @Schema(description = "商品描述",name="description",implementation = String.class)
    private String description;
    /**
     * 封面图
     */
    @Schema(description = "封面图",name="coverImg",implementation = String.class)
    private String coverImg;
    /**
     * 售价
     */
    @Schema(description = "售价",name="price",implementation = Integer.class)
    private Integer price;
    /**
     * 每人限购数量
     */
    @Schema(description = "每人限购数量",name="personLimit",implementation = Integer.class)
    private Integer personLimit;
    /**
     * 可抢购库存
     */
    @Schema(description = "可抢购库存",name="stock",implementation = Integer.class)
    private Integer stock;
    /**
     * 已售数量
     */
    @Schema(description = "已售数量",name="soldCount",implementation = Integer.class)
    private Integer soldCount;
    /**
     * 发布类型: 1-立即发布, 2-定时发布
     */
    @Schema(description = "发布类型: 1-立即发布, 2-定时发布",name="publishType",implementation = Long.class)
    private Long publishType;
    /**
     * 计划发布时间(立即发布=创建时间)
     */
    @Schema(description = "计划发布时间(立即发布=创建时间)",name="publishTime",implementation = Date.class)
    private Date publishTime;
    /**
     * 状态: 0-待发布(预告), 1-抢购中, 2-已售罄, 3-已结束
     */
    @Schema(description = "状态: 0-待发布(预告), 1-抢购中, 2-已售罄, 3-已结束",name="status",implementation = Long.class)
    private Long status;
    /**
     * 抢购开始时间(可与publish_time一致)
     */
    @Schema(description = "抢购开始时间(可与publish_time一致)",name="startTime",implementation = Date.class)
    private Date startTime;
    /**
     * 抢购结束时间
     */
    @Schema(description = "抢购结束时间",name="endTime",implementation = Date.class)
    private Date endTime;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间",name="createTime",implementation = Date.class)
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间",name="updateTime",implementation = Date.class)
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Schema(description = "逻辑删除",name="deleted",implementation = Long.class)
    private Long deleted;
}
