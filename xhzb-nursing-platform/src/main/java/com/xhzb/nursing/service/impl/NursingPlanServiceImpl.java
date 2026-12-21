package com.xhzb.nursing.service.impl;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.dto.NursingPlanDto;
import com.xhzb.nursing.dto.NursingProjectPlanDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.xhzb.nursing.mapper.NursingPlanMapper;
import com.xhzb.nursing.mapper.NursingProjectPlanMapper;
import com.xhzb.nursing.domain.NursingPlan;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.service.INursingPlanService;

/**
 * 护理计划Service业务层处理
 *
 * @author jiangshanping
 * @date 2026-12-17
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService
{
    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    /**
     * 查询护理计划（先查护理计划，再查护理项目关联，最后合并返回）
     *
     * @param id 护理计划主键
     * @return 护理计划（含护理项目关联）
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        // 先查询护理计划
        NursingPlan nursingPlan = nursingPlanMapper.selectNursingPlanById(id);
        if (nursingPlan == null)
        {
            throw new ServiceException("护理计划不存在");
        }
        // 再查询护理计划关联的护理项目
        List<NursingProjectPlan> projectPlans = nursingProjectPlanMapper.selectNursingProjectPlanByPlanId(id);
        // 最后合并护理计划与关联数据返回
        nursingPlan.setProjectPlans(projectPlans);
        return nursingPlan;
    }

    /**
     * 查询护理计划列表
     *
     * @param nursingPlan 护理计划
     * @return 护理计划
     */
    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    /**
     * 新增护理计划
     *
     * @param dto 护理计划
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNursingPlan(NursingPlanDto dto)
    {
        if (dto == null || dto.getPlanName() == null || dto.getPlanName().trim().isEmpty())
        {
            throw new ServiceException("护理计划名称不能为空");
        }
        // 新增护理计划
        NursingPlan nursingPlan = new NursingPlan();
        // 明细集合由 DTO 直接驱动，此处不做属性拷贝，避免类型不一致
        BeanUtil.copyProperties(dto, nursingPlan, "projectPlans");
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.insertNursingPlan(nursingPlan);
        // 保存护理项目关联
        saveProjectPlans(dto.getProjectPlans(), nursingPlan.getId());
        return rows;
    }

    /**
     * 修改护理计划
     *
     * @param dto 护理计划
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNursingPlan(NursingPlanDto dto)
    {
        if (dto == null || dto.getId() == null)
        {
            throw new ServiceException("护理计划ID不能为空");
        }
        // 先修改护理计划
        NursingPlan nursingPlan = new NursingPlan();
        BeanUtil.copyProperties(dto, nursingPlan, "projectPlans");
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.updateNursingPlan(nursingPlan);
        // DTO 携带了护理项目关联时，先删除旧关联数据再添加新关联数据（明细全量覆盖）；
        // 未携带关联数据（如仅修改状态）时保持原有明细不变
        if (CollUtil.isNotEmpty(dto.getProjectPlans()))
        {
            nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(dto.getId());
            saveProjectPlans(dto.getProjectPlans(), dto.getId());
        }
        return rows;
    }

    /**
     * 批量删除护理计划
     *
     * @param ids 需要删除的护理计划主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNursingPlanByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0)
        {
            return 0;
        }
        // 先删除护理计划
        int rows = nursingPlanMapper.deleteNursingPlanByIds(ids);
        // 再删除护理项目关联
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanIds(Arrays.asList(ids));
        return rows;
    }

    /**
     * 删除护理计划信息
     *
     * @param id 护理计划主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNursingPlanById(Long id)
    {
        // 先删除护理计划
        int rows = nursingPlanMapper.deleteNursingPlanById(id);
        // 再删除护理项目关联
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        return rows;
    }

    /**
     * 保存护理项目关联（批量新增）
     *
     * @param projectPlans 护理项目关联集合
     * @param planId 护理计划主键
     */
    private void saveProjectPlans(List<NursingProjectPlanDto> projectPlans, Long planId)
    {
        if (CollUtil.isEmpty(projectPlans))
        {
            return;
        }
        Date now = DateUtils.getNowDate();
        for (NursingProjectPlanDto projectPlan : projectPlans)
        {
            projectPlan.setPlanId(planId);
            projectPlan.setCreateTime(now);
        }
        nursingProjectPlanMapper.insertNursingProjectPlanBatch(projectPlans);
    }
}
