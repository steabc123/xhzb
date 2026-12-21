package com.xhzb.nursing.dto;

import java.util.Date;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 护理计划和项目关联DTO nursing_project_plan
 *
 * @author jiangshanping
 * @date 2026-12-17
 */
@Data
public class NursingProjectPlanDto
{
    /** 编号 */
    private Long id;

    /** 计划id（由后端按当前护理计划赋值） */
    private Long planId;

    /** 项目id */
    @NotNull(message = "护理项目id不能为空")
    private Long projectId;

    /** 计划执行时间 */
    @NotBlank(message = "计划执行时间不能为空")
    private String executeTime;

    /** 执行周期（0：天，1：周，2：月） */
    @NotNull(message = "执行周期不能为空")
    private Integer executeCycle;

    /** 执行频次 */
    @NotNull(message = "执行频次不能为空")
    private Integer executeFrequency;

    /** 创建时间（由后端赋值） */
    private Date createTime;

    /** 备注 */
    private String remark;
}
