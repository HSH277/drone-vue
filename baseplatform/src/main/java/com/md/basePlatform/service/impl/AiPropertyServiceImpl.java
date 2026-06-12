package com.md.basePlatform.service.impl;

import com.md.basePlatform.dto.DroneForm;
import com.md.basePlatform.service.AiPropertyService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * AI 属性生成的占位实现：按输入确定性计算建议值（无外部模型调用），便于离线演示与联调。
 */
@Service
public class AiPropertyServiceImpl implements AiPropertyService {

    @Override
    public DroneForm generate(String droneCode, String droneName, String droneType) {
        String normalizedType = StringUtils.hasText(droneType) ? droneType.trim() : "通用型";
        // 相同输入得到相同建议，便于复现与测试
        int seed = Math.abs((safe(droneCode) + safe(droneName) + normalizedType).hashCode());

        DroneForm form = new DroneForm();
        form.setDroneCode(StringUtils.hasText(droneCode) ? droneCode : "AUTO-" + (seed % 100000));
        form.setDroneName(StringUtils.hasText(droneName) ? droneName : normalizedType + "无人机");
        form.setDroneType(normalizedType);
        form.setMaxPayload(1.0 + (seed % 200) / 10.0);
        form.setMaxRange(5.0 + (seed % 800) / 10.0);
        form.setBatteryCapacity(2000 + (seed % 8000));
        form.setStatus("IDLE");
        return form;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
