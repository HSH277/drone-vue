package com.md.basePlatform.service;

import com.md.basePlatform.dto.DroneForm;

/**
 * AI 属性生成：根据编号/名称/类型等生成建议字段，供用户确认后再保存。
 * AI 属性生成接口（generate）
 */
public interface AiPropertyService {
    DroneForm generate(String droneCode, String droneName, String droneType);
}
