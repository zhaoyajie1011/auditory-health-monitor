package com.ruoyi.web.controller.auditory;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.auditory.AhmPatient;
import com.ruoyi.system.service.auditory.IAhmPatientService;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 患者管理
 */
@RestController
@RequestMapping("/auditory/patient")
public class AhmPatientController extends BaseController {

    @Autowired
    private IAhmPatientService patientService;

    @PreAuthorize("@ss.hasPermi('auditory:patient:list')")
    @GetMapping("/list")
    public TableDataInfo list(AhmPatient patient) {
        startPage();
        List<AhmPatient> list = patientService.selectPatientList(patient);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('auditory:patient:export')")
    @Log(title = "患者管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AhmPatient patient) {
        List<AhmPatient> list = patientService.selectPatientList(patient);
        ExcelUtil<AhmPatient> util = new ExcelUtil<>(AhmPatient.class);
        util.exportExcel(response, list, "患者数据");
    }

    @PreAuthorize("@ss.hasPermi('auditory:patient:query')")
    @GetMapping(value = "/{patientId}")
    public AjaxResult getInfo(@PathVariable Long patientId) {
        return success(patientService.selectPatientById(patientId));
    }

    @PreAuthorize("@ss.hasPermi('auditory:patient:add')")
    @Log(title = "患者管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AhmPatient patient) {
        return toAjax(patientService.insertPatient(patient));
    }

    @PreAuthorize("@ss.hasPermi('auditory:patient:edit')")
    @Log(title = "患者管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AhmPatient patient) {
        return toAjax(patientService.updatePatient(patient));
    }

    @PreAuthorize("@ss.hasPermi('auditory:patient:remove')")
    @Log(title = "患者管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{patientIds}")
    public AjaxResult remove(@PathVariable Long[] patientIds) {
        return toAjax(patientService.deletePatientByIds(patientIds));
    }
}

