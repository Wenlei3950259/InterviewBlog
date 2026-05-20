package com.gcode.blog.controller;

import com.gcode.blog.common.PageResult;
import com.gcode.blog.common.R;
import com.gcode.blog.entity.Interview;
import com.gcode.blog.entity.User;
import com.gcode.blog.repository.InterviewRepository;
import com.gcode.blog.repository.UserRepository;
import com.gcode.blog.security.AuthUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 面试记录接口。
 * - /interviews/mine：当前用户自己的（需登录）
 * - /interviews/public：公开面经（可游客访问）
 * - 详情：私密记录仅作者可看；公开记录任何人可看
 */
@RestController
@RequestMapping("/interviews")
public class InterviewController {

    /** 合法的结果枚举，用于参数白名单校验，防止脏数据 */
    private static final Set<String> ALLOWED_RESULT = Set.of(
            "PENDING", "PASSED", "FAILED", "OFFER", "WITHDRAW");

    private final InterviewRepository interviewRepository;
    private final UserRepository userRepository;

    public InterviewController(InterviewRepository interviewRepository, UserRepository userRepository) {
        this.interviewRepository = interviewRepository;
        this.userRepository = userRepository;
    }

    // ============== 我的面试记录 ==============

    @GetMapping("/mine")
    public R<PageResult<Map<String, Object>>> mine(
            @AuthenticationPrincipal AuthUser me,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String result) {
        requireLogin(me);
        String safeResult = (result != null && ALLOWED_RESULT.contains(result)) ? result : null;
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), Math.min(size, 50),
                Sort.by(Sort.Direction.DESC, "interviewDate", "id"));
        Page<Interview> p = interviewRepository.findMine(me.id(), nullIfBlank(keyword), safeResult, pr);
        List<Map<String, Object>> records = p.getContent().stream()
                .map(this::toBrief).collect(Collectors.toList());
        return R.ok(new PageResult<>(records, p.getTotalElements(), page, size));
    }

    @GetMapping("/mine/stats")
    public R<Map<String, Object>> myStats(@AuthenticationPrincipal AuthUser me) {
        requireLogin(me);
        List<Interview> all = interviewRepository.findByUserId(me.id());
        Map<String, Long> byResult = all.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getResult() == null ? "PENDING" : i.getResult(),
                        Collectors.counting()));
        Map<String, Long> byCompany = all.stream()
                .collect(Collectors.groupingBy(Interview::getCompany, Collectors.counting()));

        long total = all.size();
        long passed = byResult.getOrDefault("PASSED", 0L) + byResult.getOrDefault("OFFER", 0L);
        long failed = byResult.getOrDefault("FAILED", 0L);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("passRate", total == 0 ? 0 : Math.round(passed * 1000.0 / total) / 10.0);
        stats.put("failRate", total == 0 ? 0 : Math.round(failed * 1000.0 / total) / 10.0);
        stats.put("byResult", byResult);
        stats.put("byCompany", byCompany);
        return R.ok(stats);
    }

    // ============== 公开面经 ==============

    @GetMapping("/public")
    public R<PageResult<Map<String, Object>>> publicList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String company) {
        PageRequest pr = PageRequest.of(Math.max(0, page - 1), Math.min(size, 50),
                Sort.by(Sort.Direction.DESC, "interviewDate", "id"));
        Page<Interview> p = interviewRepository.findPublic(nullIfBlank(company), pr);
        List<Map<String, Object>> records = p.getContent().stream()
                .map(this::toBrief).collect(Collectors.toList());
        return R.ok(new PageResult<>(records, p.getTotalElements(), page, size));
    }

    // ============== 详情 / CRUD ==============

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        Interview i = interviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("面试记录不存在"));
        if (Boolean.FALSE.equals(i.getIsPublic())) {
            if (me == null || !me.id().equals(i.getUser().getId())) {
                throw new IllegalArgumentException("无权查看该记录");
            }
        }
        return R.ok(toFull(i));
    }

    @PostMapping
    public R<?> create(@RequestBody Map<String, Object> body, @AuthenticationPrincipal AuthUser me) {
        requireLogin(me);
        Interview i = new Interview();
        applyBody(i, body);
        User u = userRepository.findById(me.id()).orElseThrow();
        i.setUser(u);
        interviewRepository.save(i);
        return R.ok(i.getId());
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body,
                       @AuthenticationPrincipal AuthUser me) {
        requireLogin(me);
        Interview i = interviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("面试记录不存在"));
        if (!me.id().equals(i.getUser().getId())) {
            throw new IllegalArgumentException("无权编辑该记录");
        }
        applyBody(i, body);
        i.setUpdatedAt(LocalDateTime.now());
        interviewRepository.save(i);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        requireLogin(me);
        Interview i = interviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("面试记录不存在"));
        if (!me.id().equals(i.getUser().getId())) {
            throw new IllegalArgumentException("无权删除该记录");
        }
        interviewRepository.delete(i);
        return R.ok();
    }

    // ============== 工具 ==============

    private void applyBody(Interview i, Map<String, Object> body) {
        i.setCompany(str(body, "company"));
        i.setPosition(str(body, "position"));
        i.setLevel(str(body, "level"));
        i.setRound(str(body, "round"));
        i.setChannel(str(body, "channel"));
        i.setMood(str(body, "mood"));
        i.setFeedback(str(body, "feedback"));
        i.setQuestions(str(body, "questions"));
        i.setSummary(str(body, "summary"));

        Object date = body.get("interviewDate");
        if (date != null && !date.toString().isBlank()) {
            i.setInterviewDate(LocalDate.parse(date.toString().substring(0, 10)));
        }

        Object duration = body.get("duration");
        if (duration != null && !duration.toString().isBlank()) {
            i.setDuration(Integer.parseInt(duration.toString()));
        }

        Object diff = body.get("difficulty");
        if (diff != null && !diff.toString().isBlank()) {
            int d = Integer.parseInt(diff.toString());
            if (d >= 1 && d <= 5) i.setDifficulty(d);
        }

        String result = str(body, "result");
        if (result != null && ALLOWED_RESULT.contains(result)) {
            i.setResult(result);
        }

        Object pub = body.get("isPublic");
        if (pub != null) i.setIsPublic(Boolean.parseBoolean(pub.toString()));
    }

    private Map<String, Object> toBrief(Interview i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("company", i.getCompany());
        m.put("position", i.getPosition());
        m.put("level", i.getLevel());
        m.put("round", i.getRound());
        m.put("interviewDate", i.getInterviewDate());
        m.put("result", i.getResult());
        m.put("difficulty", i.getDifficulty());
        m.put("mood", i.getMood());
        m.put("isPublic", i.getIsPublic());
        if (i.getUser() != null) {
            m.put("author", Map.of(
                    "id", i.getUser().getId(),
                    "nickname", i.getUser().getNickname() == null ? i.getUser().getUsername() : i.getUser().getNickname(),
                    "avatar", i.getUser().getAvatar() == null ? "" : i.getUser().getAvatar()
            ));
        }
        return m;
    }

    private Map<String, Object> toFull(Interview i) {
        Map<String, Object> m = new HashMap<>(toBrief(i));
        m.put("channel", i.getChannel());
        m.put("duration", i.getDuration());
        m.put("feedback", i.getFeedback());
        m.put("questions", i.getQuestions());
        m.put("summary", i.getSummary());
        m.put("createdAt", i.getCreatedAt());
        m.put("updatedAt", i.getUpdatedAt());
        return m;
    }

    private static String str(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v == null ? null : v.toString();
    }

    private static String nullIfBlank(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private static void requireLogin(AuthUser me) {
        if (me == null) throw new IllegalArgumentException("请先登录");
    }
}
