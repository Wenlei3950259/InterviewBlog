package com.gcode.blog.company;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock 实现 —— v1.0 用，返回演示数据。
 * 真接入：把 application.yml 里 app.company.enrichment 切到对应实现即可。
 */
@Service
public class MockCompanyEnrichmentService implements CompanyEnrichmentService {

    @Override
    public Map<String, Object> enrich(String companyName) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", companyName);
        data.put("source", "mock");

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("industry", "互联网/软件");
        profile.put("description", companyName + "（Mock 数据，待对接企查查 Skill 后填充真实信息）");
        data.put("profile", profile);

        Map<String, Object> reg = new LinkedHashMap<>();
        reg.put("legalRepresentative", "—");
        reg.put("registeredCapital", "—");
        reg.put("establishedDate", "—");
        reg.put("status", "在业");
        reg.put("address", "—");
        reg.put("creditCode", "—");
        data.put("registration", reg);

        data.put("shareholders", List.of(
                Map.of("name", "演示股东 A", "ratio", "60%", "amount", "—"),
                Map.of("name", "演示股东 B", "ratio", "40%", "amount", "—")
        ));

        data.put("keyPersonnel", List.of(
                Map.of("name", "—", "position", "法定代表人"),
                Map.of("name", "—", "position", "总经理")
        ));

        Map<String, Object> finance = new LinkedHashMap<>();
        finance.put("revenue", "—");
        finance.put("profit", "—");
        finance.put("note", "财务数据需对接企查查后才能展示真实数值");
        data.put("finance", finance);

        Map<String, Object> contact = new LinkedHashMap<>();
        contact.put("phone", "—");
        contact.put("email", "—");
        contact.put("website", "—");
        data.put("contact", contact);

        return data;
    }
}
