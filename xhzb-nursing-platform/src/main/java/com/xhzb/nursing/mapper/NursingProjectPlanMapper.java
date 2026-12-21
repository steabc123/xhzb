package com.xhzb.nursing.mapper;

import java.util.List;
import com.xhzb.nursing.domain.NursingProjectPlan;
import com.xhzb.nursing.dto.NursingProjectPlanDto;
import org.apache.ibatis.annotations.Param;

/**
 * 护理计划和项目关联Mapper接口
 * 
 * @author jiangshanping
 * @date 2026-12-17
 */
public interface NursingProjectPlanMapper 
{
    /**
     * 查询护理计划和项目关联
     * 
     * @param id 护理计划和项目关联主键
     * @return 护理计划和项目关联
     */
    public NursingProjectPlan selectNursingProjectPlanById(Long id);

    /**
     * 查询护理计划和项目关联列表
     * 
     * @param nursingProjectPlan 护理计划和项目关联
     * @return 护理计划和项目关联集合
     */
    public List<NursingProjectPlan> selectNursingProjectPlanList(NursingProjectPlan nursingProjectPlan);

    /**
     * 新增护理计划和项目关联
     * 
     * @param nursingProjectPlan 护理计划和项目关联
     * @return 结果
     */
    public int insertNursingProjectPlan(NursingProjectPlan nursingProjectPlan);

    /**
     * 修改护理计划和项目关联
     * 
     * @param nursingProjectPlan 护理计划和项目关联
     * @return 结果
     */
    public int updateNursingProjectPlan(NursingProjectPlan nursingProjectPlan);

    /**
     * 删除护理计划和项目关联
     * 
     * @param id 护理计划和项目关联主键
     * @return 结果
     */
    public int deleteNursingProjectPlanById(Long id);

    /**
     * 批量删除护理计划和项目关联
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteNursingProjectPlanByIds(Long[] ids);

    /**
     * 根据护理计划id删除护理项目和项目关联
     *
     * @param planId 护理计划主键
     * @return 结果
     */
    public int deleteNursingProjectPlanByPlanId(Long planId);

    /**
     * 根据护理计划id集合批量删除护理项目和项目关联
     *
     * @param planIds 护理计划主键集合
     * @return 结果
     */
    public int deleteNursingProjectPlanByPlanIds(@Param("planIds") List<Long> planIds);

    /**
     * 根据护理计划id查询护理项目和项目关联列表
     *
     * @param planId 护理计划主键
     * @return 护理计划和项目关联集合
     */
    public List<NursingProjectPlan> selectNursingProjectPlanByPlanId(Long planId);

    /**
     * 批量新增护理项目和项目关联
     *
     * @param projectPlans 护理项目和项目关联集合
     * @return 结果
     */
    public int insertNursingProjectPlanBatch(@Param("projectPlans") List<NursingProjectPlanDto> projectPlans);
}
