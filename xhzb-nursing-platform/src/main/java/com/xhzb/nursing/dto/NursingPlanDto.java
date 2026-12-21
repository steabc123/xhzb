package com.xhzb.nursing.dto;

import java.util.List;

import jakarta.validation.Valid;
import lombok.Data;

/**
 * 护理计划DTO nursing_plan
 *
 * @author jiangshanping
 * @date 2026-12-17
 */
@Data
public class NursingPlanDto
{
    /** 编号（修改时必传，新增时为空由数据库自增） */
    private Long id;

    /** 排序号 */
    private Integer sortNo;

    /** 名称 */
    private String planName;

    /** 状态（0：禁用，1：启用） */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 护理项目明细列表（为空表示不改动已有明细） */
    @Valid
    private List<NursingProjectPlanDto> projectPlans;
}
