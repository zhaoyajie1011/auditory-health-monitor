package com.xzhk.web.controller.auditory;

import com.xzhk.common.annotation.Log;
import com.xzhk.common.core.controller.BaseController;
import com.xzhk.common.core.domain.AjaxResult;
import com.xzhk.common.core.page.TableDataInfo;
import com.xzhk.common.enums.BusinessType;
import com.xzhk.system.domain.auditory.AhmQuestionnaire;
import com.xzhk.system.service.auditory.IAhmQuestionnaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调查问卷管理
 */
@RestController
@RequestMapping("/auditory/questionnaire")
public class AhmQuestionnaireController extends BaseController {

    @Autowired
    private IAhmQuestionnaireService questionnaireService;

    @PreAuthorize("@ss.hasPermi('auditory:questionnaire:list')")
    @GetMapping("/list")
    public TableDataInfo list(AhmQuestionnaire questionnaire) {
        startPage();
        List<AhmQuestionnaire> list = questionnaireService.selectQuestionnaireList(questionnaire);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('auditory:questionnaire:query')")
    @GetMapping("/{qId}")
    public AjaxResult getInfo(@PathVariable Long qId) {
        return success(questionnaireService.selectQuestionnaireById(qId));
    }

    @GetMapping("/byPatient/{patientId}")
    public AjaxResult getByPatient(@PathVariable Long patientId) {
        return success(questionnaireService.selectQuestionnaireByPatientId(patientId));
    }

    @PreAuthorize("@ss.hasPermi('auditory:questionnaire:add')")
    @Log(title = "调查问卷", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AhmQuestionnaire questionnaire) {
        return toAjax(questionnaireService.insertQuestionnaire(questionnaire));
    }

    @PreAuthorize("@ss.hasPermi('auditory:questionnaire:edit')")
    @Log(title = "调查问卷", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AhmQuestionnaire questionnaire) {
        return toAjax(questionnaireService.updateQuestionnaire(questionnaire));
    }

    @PreAuthorize("@ss.hasPermi('auditory:questionnaire:remove')")
    @Log(title = "调查问卷", businessType = BusinessType.DELETE)
    @DeleteMapping("/{qIds}")
    public AjaxResult remove(@PathVariable Long[] qIds) {
        return toAjax(questionnaireService.deleteQuestionnaireByIds(qIds));
    }
}

