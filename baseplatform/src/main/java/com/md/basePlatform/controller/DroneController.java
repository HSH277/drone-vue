package com.md.basePlatform.controller;

import com.md.basePlatform.dto.DroneForm;
import com.md.basePlatform.entity.Drone;
import com.md.basePlatform.service.AiPropertyService;
import com.md.basePlatform.service.DroneService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * 无人机页面控制器：列表、增删改及 AI 属性生成（Thymeleaf 表单提交）。
 * 权限由 Shiro {@link RequiresPermissions} 控制。
 */
@Controller
public class DroneController {

    private final DroneService droneService;
    private final AiPropertyService aiPropertyService;

    public DroneController(DroneService droneService, AiPropertyService aiPropertyService) {
        this.droneService = droneService;
        this.aiPropertyService = aiPropertyService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/drones";
    }

    @GetMapping("/drones")
    @RequiresPermissions("drone:view")
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Drone> drones = droneService.list(keyword);
        model.addAttribute("drones", drones);
        model.addAttribute("keyword", keyword);
        return "drone-list";
    }

    @GetMapping("/drones/new")
    @RequiresPermissions("drone:add")
    public String createPage(Model model) {
        model.addAttribute("droneForm", new DroneForm());
        model.addAttribute("editMode", false);
        return "drone-form";
    }

    @PostMapping("/drones/new")
    @RequiresPermissions("drone:add")
    public String create(@Valid @ModelAttribute("droneForm") DroneForm form,
                         BindingResult result,
                         @RequestParam(value = "generatedByAi", defaultValue = "false") boolean generatedByAi,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("editMode", false);
            return "drone-form";
        }
        droneService.create(form, generatedByAi);
        return "redirect:/drones";
    }

    @GetMapping("/drones/{id}/edit")
    @RequiresPermissions("drone:edit")
    public String editPage(@PathVariable("id") Long id, Model model) {
        Drone drone = droneService.getById(id);
        if (drone == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        DroneForm form = new DroneForm();
        form.setDroneCode(drone.getDroneCode());
        form.setDroneName(drone.getDroneName());
        form.setDroneType(drone.getDroneType());
        form.setMaxPayload(drone.getMaxPayload());
        form.setMaxRange(drone.getMaxRange());
        form.setBatteryCapacity(drone.getBatteryCapacity());
        form.setStatus(drone.getStatus());
        model.addAttribute("droneId", id);
        model.addAttribute("droneForm", form);
        model.addAttribute("editMode", true);
        return "drone-form";
    }

    @PostMapping("/drones/{id}/edit")
    @RequiresPermissions("drone:edit")
    public String edit(@PathVariable("id") Long id,
                       @Valid @ModelAttribute("droneForm") DroneForm form,
                       BindingResult result,
                       @RequestParam(value = "generatedByAi", defaultValue = "false") boolean generatedByAi,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("droneId", id);
            model.addAttribute("editMode", true);
            return "drone-form";
        }
        droneService.update(id, form, generatedByAi);
        return "redirect:/drones";
    }

    @PostMapping("/drones/{id}/delete")
    @RequiresPermissions("drone:delete")
    public String delete(@PathVariable("id") Long id) {
        droneService.delete(id);
        return "redirect:/drones";
    }

    @PostMapping("/drones/ai-generate")
    @RequiresPermissions("drone:add")
    public String aiGenerate(@RequestParam(value = "droneCode", required = false) String droneCode,
                             @RequestParam(value = "droneName", required = false) String droneName,
                             @RequestParam(value = "droneType", required = false) String droneType,
                             Model model) {
        DroneForm generated = aiPropertyService.generate(droneCode, droneName, droneType);
        model.addAttribute("droneForm", generated);
        model.addAttribute("editMode", false);
        model.addAttribute("generatedByAi", true);
        model.addAttribute("message", "AI 属性生成完成，请确认后保存");
        return "drone-form";
    }
}
