package com.md.basePlatform.service.impl;

import com.md.basePlatform.dto.DroneForm;
import com.md.basePlatform.entity.Drone;
import com.md.basePlatform.mapper.DroneMapper;
import com.md.basePlatform.service.DroneService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 无人机业务逻辑层实现类
 * 功能：实现无人机的列表查询、详情查询、新增、修改、删除业务
 * 包含：编号唯一校验、事务控制、关键词模糊查询格式化、DTO转实体等核心逻辑
 * 依赖：DroneMapper 完成数据库操作
 * 被 Controller 层调用
 *
 * @author 你的名字
 * @date 2025-xx-xx
 */
@Service
public class DroneServiceImpl implements DroneService {

    /**
     * 注入数据访问层：无人机Mapper
     * 采用构造器注入（Spring推荐方式）
     */
    private final DroneMapper droneMapper;

    /**
     * 构造器注入 DroneMapper
     * @param droneMapper 数据访问接口
     */
    public DroneServiceImpl(DroneMapper droneMapper) {
        this.droneMapper = droneMapper;
    }

    /**
     * 关键词模糊查询无人机列表
     * 1. 对关键词做非空判断
     * 2. 统一拼接 %keyword% 适配 MySQL/SQLite 模糊查询
     * 3. 调用 Mapper 执行查询
     *
     * @param keyword 搜索关键词
     * @return 无人机列表
     */
    @Override
    public List<Drone> list(String keyword) {
        // 统一处理模糊查询格式：有值则包 %，无值则传 null
        String normalized = StringUtils.hasText(keyword) ? "%" + keyword.trim() + "%" : null;
        return droneMapper.selectByKeyword(normalized);
    }

    /**
     * 根据ID查询无人机详情
     * 直接调用Mapper根据主键查询
     *
     * @param id 无人机主键ID
     * @return 无人机实体
     */
    @Override
    public Drone getById(Long id) {
        return droneMapper.selectById(id);
    }

    /**
     * 新增无人机
     * 事务控制：任何异常都回滚
     * 业务逻辑：
     * 1. 校验无人机编号是否重复
     * 2. DTO 转实体对象
     * 3. 设置AI生成标识
     * 4. 插入数据库
     *
     * @param form 前端提交的无人机表单
     * @param generatedByAi 是否AI生成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(DroneForm form, boolean generatedByAi) {
        // 校验：无人机编号不能重复
        Drone duplicate = droneMapper.selectByCode(form.getDroneCode());
        if (duplicate != null) {
            throw new IllegalArgumentException("无人机编号已存在");
        }

        // DTO 转为数据库实体
        Drone drone = toEntity(form);
        // 设置AI生成标识
        drone.setGeneratedByAi(generatedByAi);
        // 执行插入
        droneMapper.insert(drone);
    }

    /**
     * 更新无人机信息
     * 事务控制：任何异常都回滚
     * 业务逻辑：
     * 1. 校验记录是否存在
     * 2. 校验编号是否重复（排除自身）
     * 3. DTO 转实体并设置ID
     * 4. 更新数据库
     *
     * @param id 要修改的无人机ID
     * @param form 前端提交的修改表单
     * @param generatedByAi 是否AI生成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DroneForm form, boolean generatedByAi) {
        // 校验：要修改的记录必须存在
        Drone existing = droneMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("记录不存在");
        }

        // 校验：编号重复时，排除当前正在修改的记录
        Drone duplicate = droneMapper.selectByCode(form.getDroneCode());
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new IllegalArgumentException("无人机编号已存在");
        }

        // DTO 转实体
        Drone drone = toEntity(form);
        // 必须设置ID才能根据ID更新
        drone.setId(id);
        // 设置AI生成标识
        drone.setGeneratedByAi(generatedByAi);
        // 执行更新
        droneMapper.updateById(drone);
    }

    /**
     * 根据ID删除无人机
     * 事务控制：异常回滚
     *
     * @param id 要删除的无人机ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        droneMapper.deleteById(id);
    }

    /**
     * 工具方法：将前端表单DTO（DroneForm）转换为数据库实体（Drone）
     * 作用：隔离前端参数与数据库实体，解耦分层
     *
     * @param form 前端提交的无人机表单
     * @return Drone 实体对象
     */
    private Drone toEntity(DroneForm form) {
        Drone drone = new Drone();
        drone.setDroneCode(form.getDroneCode());
        drone.setDroneName(form.getDroneName());
        drone.setDroneType(form.getDroneType());
        drone.setMaxPayload(form.getMaxPayload());
        drone.setMaxRange(form.getMaxRange());
        drone.setBatteryCapacity(form.getBatteryCapacity());
        drone.setStatus(form.getStatus());
        return drone;
    }
}