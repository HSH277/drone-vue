package com.md.basePlatform.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 新增/编辑表单 DTO，供 REST API 接收参数与 Bean Validation 校验。
 */
public class DroneForm {
    @NotBlank(message = "无人机编号不能为空")
    @Size(max = 64, message = "无人机编号长度不能超过64")
    private String droneCode;

    @NotBlank(message = "无人机名称不能为空")
    @Size(max = 128, message = "无人机名称长度不能超过128")
    private String droneName;

    @NotBlank(message = "无人机类型不能为空")
    @Size(max = 64, message = "无人机类型长度不能超过64")
    private String droneType;

    @NotNull(message = "最大载重不能为空")
    @DecimalMin(value = "0.1", message = "最大载重必须大于0")
    private Double maxPayload;

    @NotNull(message = "最大航程不能为空")
    @DecimalMin(value = "0.1", message = "最大航程必须大于0")
    private Double maxRange;

    @NotNull(message = "电池容量不能为空")
    @Min(value = 1, message = "电池容量必须大于0")
    private Integer batteryCapacity;

    @NotBlank(message = "状态不能为空")
    private String status;

    public String getDroneCode() {
        return droneCode;
    }

    public void setDroneCode(String droneCode) {
        this.droneCode = droneCode;
    }

    public String getDroneName() {
        return droneName;
    }

    public void setDroneName(String droneName) {
        this.droneName = droneName;
    }

    public String getDroneType() {
        return droneType;
    }

    public void setDroneType(String droneType) {
        this.droneType = droneType;
    }

    public Double getMaxPayload() {
        return maxPayload;
    }

    public void setMaxPayload(Double maxPayload) {
        this.maxPayload = maxPayload;
    }

    public Double getMaxRange() {
        return maxRange;
    }

    public void setMaxRange(Double maxRange) {
        this.maxRange = maxRange;
    }

    public Integer getBatteryCapacity() {
        return batteryCapacity;
    }

    public void setBatteryCapacity(Integer batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
