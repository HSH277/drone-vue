package com.md.basePlatform.mapper;

import com.md.basePlatform.entity.Drone;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 无人机模块 数据访问层（Mapper）
 * 功能：负责与数据库进行交互，执行无人机表的增删改查操作
 * 对应的SQL映射文件：classpath:mapper/DroneMapper.xml
 *
 * 注意：
 * 1. 本接口所有方法都在XML文件中编写对应的SQL语句实现
 * 2. @Param 用于给参数命名，确保XML中能正确识别参数
 * 3. selectByKeyword 方法的 keyword 模糊查询格式 %xxx% 由Service层负责拼接
 *
 * @author 你的名字
 * @date 2025-xx-xx
 */
public interface DroneMapper {

    /**
     * 新增无人机信息
     *
     * @param drone 无人机实体对象，包含需要插入的所有字段数据
     * @return 受影响的行数（1=插入成功，0=插入失败）
     */
    int insert(Drone drone);

    /**
     * 根据主键ID更新无人机信息
     * 只更新传入对象中不为null的字段
     *
     * @param drone 包含主键ID和需要更新字段的无人机实体
     * @return 受影响的行数（1=更新成功，0=无数据更新）
     */
    int updateById(Drone drone);

    /**
     * 根据主键ID删除无人机信息
     *
     * @param id 无人机主键ID
     * @return 受影响的行数（1=删除成功，0=删除失败）
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据主键ID查询单条无人机信息
     *
     * @param id 无人机主键ID
     * @return 匹配的无人机实体对象，无结果返回null
     */
    Drone selectById(@Param("id") Long id);

    /**
     * 根据无人机编号（droneCode）唯一查询无人机信息
     * droneCode 通常为业务唯一编码
     *
     * @param droneCode 无人机编号
     * @return 匹配的无人机实体对象，无结果返回null
     */
    Drone selectByCode(@Param("droneCode") String droneCode);

    /**
     * 根据关键词模糊查询无人机列表
     * 可匹配：无人机名称、编号、型号等字段（具体看XML实现）
     *
     * 注意：关键词的模糊格式 %keyword% 由Service层处理，Mapper只负责接收查询
     *
     * @param keyword 模糊查询关键词
     * @return 匹配的无人机列表，无数据返回空集合
     */
    List<Drone> selectByKeyword(@Param("keyword") String keyword);
}