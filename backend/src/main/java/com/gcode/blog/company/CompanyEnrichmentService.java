package com.gcode.blog.company;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 公司情报数据增强接口 —— Skill 接入点。
 * <p>
 * v1.0 默认使用 {@link MockCompanyEnrichmentService} Mock 实现，避免依赖外部 API；
 * v1.2 接入企查查 Skill 时，新增一个 Spring Bean 实现该接口并标 @Primary 即可替换。
 */
public interface CompanyEnrichmentService {

    /**
     * 拉取公司详细信息。返回结构化 Map，不同字段对应不同 Skill 能力：
     * <ul>
     *     <li>profile  企业简介 / 行业</li>
     *     <li>registration 工商登记（法人、注册资本、成立日期…）</li>
     *     <li>shareholders 股东 [{name, ratio, amount}]</li>
     *     <li>keyPersonnel 主要管理人员 [{name, position}]</li>
     *     <li>finance  财务核心指标</li>
     *     <li>listing  上市信息（可空）</li>
     *     <li>contact  联系方式</li>
     * </ul>
     * 实现可只返回部分字段。
     */
    Map<String, Object> enrich(String companyName);

    /** 默认空实现，方便子类按需重写 */
    default Map<String, Object> empty(String name) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("source", "empty");
        return m;
    }
}
