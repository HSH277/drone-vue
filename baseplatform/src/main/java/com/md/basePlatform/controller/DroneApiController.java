package com.md.basePlatform.controller;

import com.md.basePlatform.common.Result;
import com.md.basePlatform.dto.DroneForm;
import com.md.basePlatform.entity.Drone;
import com.md.basePlatform.service.AiPropertyService;
import com.md.basePlatform.service.DroneService;
import org.apache.shiro.SecurityUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 无人机 REST API 控制器 —— 提供无人机的增删改查及 AI 属性生成。
 *
 * 路径前缀：/api/drones
 * 所有接口均需 JWT 认证（由 JwtFilter 拦截 /api/** 路径统一处理）。
 * 权限控制：每个方法开头显式调用 {@code SecurityUtils.getSubject().checkPermission()} 校验权限。
 *
 * 权限清单（定义在 shiro-users.ini）：
 *   admin     — drone:view, drone:add, drone:edit, drone:delete
 *   operator  — drone:view, drone:add, drone:edit（无删除权限）
 */
@RestController
@RequestMapping("/api/drones")
public class DroneApiController {

    /** 无人机核心业务服务 */
    private final DroneService droneService;

    /** AI 属性生成服务（占位实现，按输入哈希计算建议值） */
    private final AiPropertyService aiPropertyService;

    public DroneApiController(DroneService droneService, AiPropertyService aiPropertyService) {
        this.droneService = droneService;
        this.aiPropertyService = aiPropertyService;
    }

    /**
     * 无人机列表查询 —— 支持按关键词模糊搜索（编号/名称/类型）。
     *
     * @param keyword 可选搜索关键词，为空则返回全部
     * @return 无人机列表，按 ID 倒序排列
     */
    @GetMapping
    public Result<List<Drone>> list(@RequestParam(value = "keyword", required = false) String keyword) {
        SecurityUtils.getSubject().checkPermission("drone:view");
        return Result.ok(droneService.list(keyword));
    }

    /**
     * 根据 ID 查询单个无人机详情。
     *
     * @param id 无人机主键 ID
     * @return 无人机实体，不存在则返回 404 错误
     */
    @GetMapping("/{id}")
    public Result<Drone> getById(@PathVariable("id") Long id) {
        SecurityUtils.getSubject().checkPermission("drone:view");
        Drone drone = droneService.getById(id);
        if (drone == null) {
            return Result.fail(404, "记录不存在");
        }
        return Result.ok(drone);
    }

    /**
     * 新增无人机 —— 提交表单数据并保存到数据库。
     *
     * 业务校验（Service 层）：
     *   - 无人机编号不能与已有记录重复
     *   - 所有必填字段通过 @Valid 注解校验
     *
     * @param form          前端提交的无人机表单（DTO），由 @Valid 自动校验
     * @param generatedByAi 是否由 AI 生成，影响实体中的 generatedByAi 标记字段
     * @return 成功无数据返回
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody DroneForm form,
                               @RequestParam(value = "generatedByAi", defaultValue = "false") boolean generatedByAi) {
        SecurityUtils.getSubject().checkPermission("drone:add");
        droneService.create(form, generatedByAi);
        return Result.ok(null);
    }

    /**
     * 编辑无人机 —— 根据 ID 更新已有记录。
     *
     * 业务校验（Service 层）：
     *   - 目标记录必须存在
     *   - 修改后的编号不能与其他记录冲突（排除自身）
     *
     * @param id            要编辑的无人机主键 ID
     * @param form          更新后的表单数据
     * @param generatedByAi 是否由 AI 生成
     * @return 成功无数据返回
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") Long id,
                               @Valid @RequestBody DroneForm form,
                               @RequestParam(value = "generatedByAi", defaultValue = "false") boolean generatedByAi) {
        SecurityUtils.getSubject().checkPermission("drone:edit");
        droneService.update(id, form, generatedByAi);
        return Result.ok(null);
    }

    /**
     * 删除无人机 —— 根据 ID 删除记录（仅 admin 角色有此权限）。
     *
     * 权限控制：checkPermission("drone:delete") 对 operator 角色会抛出 UnauthorizedException，
     * 被 GlobalExceptionHandler 捕获后返回 403 JSON 响应。
     *
     * @param id 要删除的无人机主键 ID
     * @return 成功无数据返回
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        SecurityUtils.getSubject().checkPermission("drone:delete");
        droneService.delete(id);
        return Result.ok(null);
    }

    /**
     * AI 属性生成 —— 根据编号/名称/类型自动计算无人机属性建议值。
     *
     * 当前为确定性算法实现（基于输入哈希），无外部 AI 模型调用。
     * 适用于离线演示和开发联调。
     *
     * @param droneCode 无人机编号（可选，为空则自动生成 AUTO-xxx 格式）
     * @param droneName 无人机名称（可选，为空则按类型自动命名）
     * @param droneType 无人机类型（可选，默认"通用型"）
     * @return 生成的建议表单数据（DroneForm），前端呈现后由用户确认再保存
     */
    @PostMapping("/ai-generate")
    public Result<DroneForm> aiGenerate(@RequestParam(value = "droneCode", required = false) String droneCode,
                                        @RequestParam(value = "droneName", required = false) String droneName,
                                        @RequestParam(value = "droneType", required = false) String droneType) {
        SecurityUtils.getSubject().checkPermission("drone:add");
        return Result.ok(aiPropertyService.generate(droneCode, droneName, droneType));
    }
}
