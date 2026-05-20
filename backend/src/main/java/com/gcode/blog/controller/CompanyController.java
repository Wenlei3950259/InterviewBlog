package com.gcode.blog.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gcode.blog.common.PageResult;
import com.gcode.blog.common.R;
import com.gcode.blog.company.CompanyEnrichmentService;
import com.gcode.blog.entity.Company;
import com.gcode.blog.repository.CompanyRepository;
import com.gcode.blog.repository.InterviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公司情报接口。
 * - 列表 / 详情：游客可看
 * - 创建 / 同步详细信息：管理员
 */
@RestController
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyRepository companyRepository;
    private final InterviewRepository interviewRepository;
    private final CompanyEnrichmentService enrichmentService;
    private final ObjectMapper mapper = new ObjectMapper();

    public CompanyController(CompanyRepository companyRepository,
                             InterviewRepository interviewRepository,
                             CompanyEnrichmentService enrichmentService) {
        this.companyRepository = companyRepository;
        this.interviewRepository = interviewRepository;
        this.enrichmentService = enrichmentService;
    }

    @GetMapping
    public R<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword) {
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), Math.min(size, 50),
                Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Company> p = companyRepository.search(
                (keyword == null || keyword.isBlank()) ? null : keyword, pr);
        List<Map<String, Object>> records = p.getContent().stream()
                .map(this::toBrief).collect(Collectors.toList());
        return R.ok(new PageResult<>(records, p.getTotalElements(), page, size));
    }

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Company c = companyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("公司不存在"));
        Map<String, Object> data = toFull(c);
        // 该公司公开面经数量
        data.put("publicInterviewCount", interviewRepository.countByCompanyAndIsPublicTrue(c.getName()));
        return R.ok(data);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> create(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("公司名称不能为空");
        Company c = companyRepository.findByName(name).orElseGet(Company::new);
        c.setName(name);
        c.setAliases((String) body.getOrDefault("aliases", c.getAliases()));
        c.setIndustry((String) body.getOrDefault("industry", c.getIndustry()));
        c.setScale((String) body.getOrDefault("scale", c.getScale()));
        c.setLocation((String) body.getOrDefault("location", c.getLocation()));
        c.setTags((String) body.getOrDefault("tags", c.getTags()));
        c.setLogo((String) body.getOrDefault("logo", c.getLogo()));
        c.setDescription((String) body.getOrDefault("description", c.getDescription()));
        c.setUpdatedAt(LocalDateTime.now());
        companyRepository.save(c);
        return R.ok(c.getId());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> delete(@PathVariable Long id) {
        companyRepository.deleteById(id);
        return R.ok();
    }

    /**
     * 通过 Skill 拉取详细信息并写入 extraJson。
     * v1.0：Mock；v1.2：替换为企查查 Skill 实现。
     */
    @PostMapping("/{id}/sync")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Map<String, Object>> sync(@PathVariable Long id) {
        Company c = companyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("公司不存在"));
        Map<String, Object> enriched = enrichmentService.enrich(c.getName());
        try {
            c.setExtraJson(mapper.writeValueAsString(enriched));
        } catch (Exception e) {
            throw new RuntimeException("数据写入失败", e);
        }
        c.setLastSyncAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        companyRepository.save(c);
        return R.ok(enriched);
    }

    private Map<String, Object> toBrief(Company c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("name", c.getName());
        m.put("industry", c.getIndustry());
        m.put("scale", c.getScale());
        m.put("location", c.getLocation());
        m.put("rating", c.getRating());
        m.put("tags", c.getTags() == null ? List.of()
                : List.of(c.getTags().split(",")).stream().map(String::trim).filter(s -> !s.isEmpty()).toList());
        m.put("logo", c.getLogo());
        return m;
    }

    private Map<String, Object> toFull(Company c) {
        Map<String, Object> m = new HashMap<>(toBrief(c));
        m.put("description", c.getDescription());
        m.put("aliases", c.getAliases());
        m.put("lastSyncAt", c.getLastSyncAt());
        if (c.getExtraJson() != null && !c.getExtraJson().isBlank()) {
            try {
                Map<String, Object> extra = mapper.readValue(c.getExtraJson(), new TypeReference<>() {});
                m.put("extra", extra);
            } catch (Exception e) {
                m.put("extra", Map.of());
            }
        } else {
            m.put("extra", Map.of());
        }
        return m;
    }
}
