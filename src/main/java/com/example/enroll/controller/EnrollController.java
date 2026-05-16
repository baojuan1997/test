package com.example.enroll.controller;

import com.example.enroll.dto.EnrollResponse;
import com.example.enroll.entity.EnrollRecord;
import com.example.enroll.service.EnrollService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 选课管理 Controller
 * 仅负责请求接收、参数校验、响应封装，不含任何业务逻辑
 */
@Controller
@RequestMapping("/api/enroll")
@CrossOrigin(origins = "*")
public class EnrollController {

    private final EnrollService enrollService;

    public EnrollController(EnrollService enrollService) {
        this.enrollService = enrollService;
    }

    /**
     * 首页：展示样例初始数据
     */
    @GetMapping("/")
    public String index(Model model) {
        List<EnrollRecord> records = enrollService.getAll();
        model.addAttribute("records", records);
        return "index";
    }

    /**
     * GET /api/enroll/ 兼容别名
     */
    @GetMapping("")
    public String indexAlias(Model model) {
        return index(model);
    }

    /**
     * CSV 批量导入接口
     * POST /api/enroll/import
     * Body: csvText (raw text)
     */
    @PostMapping("/import")
    @ResponseBody
    public EnrollResponse importEnrollments(@RequestBody String csvText) {
        try {
            List<EnrollRecord> result = enrollService.importEnrollments(csvText);
            if (result.isEmpty()) {
                return EnrollResponse.success(result, "CSV 为空或解析失败，无有效记录");
            }
            return EnrollResponse.success(result, "导入成功，共 " + result.size() + " 条记录");
        } catch (Exception e) {
            return EnrollResponse.fail("导入异常：" + e.getMessage());
        }
    }

    /**
     * 关键词检索接口
     * GET /api/enroll/search?keyword=xxx
     */
    @GetMapping("/search")
    @ResponseBody
    public EnrollResponse search(@RequestParam String keyword) {
        try {
            List<EnrollRecord> result = enrollService.search(keyword);
            if (result.isEmpty()) {
                return EnrollResponse.success(result, "无匹配选课记录");
            }
            return EnrollResponse.success(result, "找到 " + result.size() + " 条匹配记录");
        } catch (Exception e) {
            return EnrollResponse.fail("检索异常：" + e.getMessage());
        }
    }
}
