package com.md.basePlatform.service;

import com.md.basePlatform.dto.DroneForm;
import com.md.basePlatform.entity.Drone;

import java.util.List;

/**
 * 无人机模块 业务逻辑层接口
 * 功能：定义无人机相关的业务操作规范，包含查询、新增、修改、删除等核心业务
 * 业务实现类存放路径：com.md.basePlatform.service.impl
 * 上层调用方：Controller 层
 *
 * @author 你的名字
 * @date 2025-xx-xx
 */
public interface DroneService {

    /**
     * 根据关键词模糊查询无人机列表
     * 支持：无人机编号、名称、型号等字段模糊匹配
     *
     * @param keyword 查询关键词，为空则查询全部
     * @return 无人机实体列表
     */
    List<Drone> list(String keyword);

    /**
     * 根据无人机主键ID查询单条详情
     *
     * @param id 无人机数据库主键ID
     * @return 对应的无人机实体，不存在则返回null
     */
    Drone getById(Long id);

    /**
     * 创建（新增）无人机信息
     * 业务逻辑：参数校验 → 数据转换 → 调用Mapper插入数据库
     *
     * @param form 前端传入的无人机表单数据（DTO）
     * @param generatedByAi 是否由AI生成标识
     */
    void create(DroneForm form, boolean generatedByAi);

    /**
     * 根据ID更新无人机信息
     * 业务逻辑：校验数据存在性 → 封装更新数据 → 调用Mapper更新数据库
     *
     * @param id 待修改的无人机主键ID
     * @param form 前端传入的修改表单数据
     * @param generatedByAi 是否由AI生成标识
     */
    void update(Long id, DroneForm form, boolean generatedByAi);

    /**
     * 根据ID删除无人机信息
     * 业务逻辑：校验数据存在性 → 调用Mapper执行删除
     *
     * @param id 待删除的无人机主键ID
     */
    void delete(Long id);
}