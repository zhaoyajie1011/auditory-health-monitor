package com.ruoyi.web.controller.auditory;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.auditory.IAhmDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页统计数据
 */
@RestController
@RequestMapping("/auditory/dashboard")
public class AhmDashboardController extends BaseController {

    @Autowired
    private IAhmDashboardService dashboardService;

    @GetMapping("/stats")
    public AjaxResult stats() {
        return AjaxResult.success(dashboardService.getDashboardStats());
    }
}

