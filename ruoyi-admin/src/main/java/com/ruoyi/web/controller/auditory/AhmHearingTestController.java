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
import com.ruoyi.system.domain.auditory.AhmHearingTest;
import com.ruoyi.system.service.auditory.IAhmHearingTestService;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 听力测试管理
 */
@RestController
@RequestMapping("/auditory/hearingtest")
public class AhmHearingTestController extends BaseController {

    @Autowired
    private IAhmHearingTestService hearingTestService;

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:list')")
    @GetMapping("/list")
    public TableDataInfo list(AhmHearingTest hearingTest) {
        startPage();
        List<AhmHearingTest> list = hearingTestService.selectHearingTestList(hearingTest);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:export')")
    @Log(title = "听力测试", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AhmHearingTest hearingTest) {
        List<AhmHearingTest> list = hearingTestService.selectHearingTestList(hearingTest);
        ExcelUtil<AhmHearingTest> util = new ExcelUtil<>(AhmHearingTest.class);
        util.exportExcel(response, list, "听力测试数据");
    }

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:query')")
    @GetMapping("/{testId}")
    public AjaxResult getInfo(@PathVariable Long testId) {
        return success(hearingTestService.selectHearingTestById(testId));
    }

    @GetMapping("/byPatient/{patientId}")
    public AjaxResult getByPatient(@PathVariable Long patientId) {
        return success(hearingTestService.selectHearingTestByPatientId(patientId));
    }

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:add')")
    @Log(title = "听力测试", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AhmHearingTest hearingTest) {
        return toAjax(hearingTestService.insertHearingTest(hearingTest));
    }

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:edit')")
    @Log(title = "听力测试", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AhmHearingTest hearingTest) {
        return toAjax(hearingTestService.updateHearingTest(hearingTest));
    }

    @PreAuthorize("@ss.hasPermi('auditory:hearingtest:remove')")
    @Log(title = "听力测试", businessType = BusinessType.DELETE)
    @DeleteMapping("/{testIds}")
    public AjaxResult remove(@PathVariable Long[] testIds) {
        return toAjax(hearingTestService.deleteHearingTestByIds(testIds));
    }
}

