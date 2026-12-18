package com.xhzb.nursing.service.impl;

import java.util.List;
import com.xhzb.common.utils.DateUtils;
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
     * 查询护理计划
     * 
     * @param id 护理计划主键
     * @return 护理计划
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        NursingPlan nursingPlan = nursingPlanMapper.selectNursingPlanById(id);
        if (nursingPlan != null)
        {
            nursingPlan.setProjectPlans(nursingProjectPlanMapper.selectNursingProjectPlanList(buildQueryByPlanId(id)));
        }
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
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.insertNursingPlan(nursingPlan);
        // 保存护理项目明细
        saveProjectPlans(nursingPlan);
        return rows;
    }

    /**
     * 修改护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.updateNursingPlan(nursingPlan);
        // 明细全量覆盖：仅在传入了明细时重建，未传入（如仅修改状态）时保持原有明细
        if (nursingPlan.getProjectPlans() != null)
        {
            nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(nursingPlan.getId());
            saveProjectPlans(nursingPlan);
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
        for (Long id : ids)
        {
            nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        }
        return nursingPlanMapper.deleteNursingPlanByIds(ids);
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
        nursingProjectPlanMapper.deleteNursingProjectPlanByPlanId(id);
        return nursingPlanMapper.deleteNursingPlanById(id);
    }

    /**
     * 构造按护理计划id查询的明细查询条件
     *
     * @param planId 护理计划主键
     * @return 查询条件
     */
    private NursingProjectPlan buildQueryByPlanId(Long planId)
    {
        NursingProjectPlan query = new NursingProjectPlan();
        query.setPlanId(planId);
        return query;
    }

    /**
     * 保存护理项目明细
     *
     * @param nursingPlan 护理计划
     */
    private void saveProjectPlans(NursingPlan nursingPlan)
    {
        List<NursingProjectPlan> projectPlans = nursingPlan.getProjectPlans();
        if (projectPlans == null || projectPlans.isEmpty())
        {
            return;
        }
        for (NursingProjectPlan projectPlan : projectPlans)
        {
            projectPlan.setId(null);
            projectPlan.setPlanId(nursingPlan.getId());
            projectPlan.setCreateTime(DateUtils.getNowDate());
            nursingProjectPlanMapper.insertNursingProjectPlan(projectPlan);
        }
    }
}
