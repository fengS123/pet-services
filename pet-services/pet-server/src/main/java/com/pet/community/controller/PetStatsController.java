package com.pet.community.controller;

import cn.hutool.core.util.StrUtil;
import com.pet.community.dto.Result;
import com.pet.community.dto.UserDTO;
import com.pet.community.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 萌宠之家 UV 统计（Redis HyperLogLog）与全局唯一 ID 演示。
 */
@RestController
@RequestMapping("/pet/stats")
public class PetStatsController {

    private static final String UV_KEY_PREFIX = "uv:pet:";
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 记录一次访问，PFADD 将同一个访客写入当日 HyperLogLog。
     * visitor 可传稳定访客标识；不传时优先使用登录用户，其次使用请求头 X-Visitor-Id 或客户端 IP。
     */
    @PostMapping("/uv/record")
    public Result recordUv(@RequestParam(value = "visitor", required = false) String visitor,
                           HttpServletRequest request) {
        String visitorId = visitor;
        if (StrUtil.isBlank(visitorId)) {
            UserDTO user = UserHolder.getUser();
            if (user != null) {
                visitorId = "user:" + user.getId();
            } else if (StrUtil.isNotBlank(request.getHeader("X-Visitor-Id"))) {
                visitorId = request.getHeader("X-Visitor-Id");
            } else {
                visitorId = "ip:" + request.getRemoteAddr();
            }
        }
        String date = LocalDate.now().toString();
        String key = UV_KEY_PREFIX + date;
        Long added = stringRedisTemplate.opsForHyperLogLog().add(key, visitorId);
        Long uv = stringRedisTemplate.opsForHyperLogLog().size(key);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("date", date);
        result.put("visitor", visitorId);
        result.put("added", added);
        result.put("uv", uv);
        return Result.ok(result);
    }

    /**
     * 查询某天（默认今天）的 UV，Redis PFCOUNT 基数估算结果。
     */
    @GetMapping("/uv")
    public Result uv(@RequestParam(value = "date", required = false) String date) {
        LocalDate localDate;
        try {
            localDate = StrUtil.isBlank(date) ? LocalDate.now() : LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return Result.fail("日期格式应为 yyyy-MM-dd");
        }
        String key = UV_KEY_PREFIX + localDate;
        Long uv = stringRedisTemplate.opsForHyperLogLog().size(key);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("date", localDate.toString());
        result.put("uv", uv);
        return Result.ok(result);
    }

    /**
     * 合并多天 HyperLogLog 统计区间 UV（PFMERGE），适用于 UV 周报/月报。
     */
    @GetMapping("/uv/range")
    public Result uvRange(@RequestParam("begin") String begin,
                          @RequestParam("end") String end) {
        LocalDate beginDate;
        LocalDate endDate;
        try {
            beginDate = LocalDate.parse(begin);
            endDate = LocalDate.parse(end);
        } catch (DateTimeParseException e) {
            return Result.fail("日期格式应为 yyyy-MM-dd");
        }
        if (endDate.isBefore(beginDate)) {
            return Result.fail("结束日期不能早于开始日期");
        }
        if (beginDate.plusDays(366).isBefore(endDate)) {
            return Result.fail("统计区间不能超过一年");
        }
        List<String> keys = new ArrayList<>();
        for (LocalDate date = beginDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            keys.add(UV_KEY_PREFIX + date);
        }
        String destKey = UV_KEY_PREFIX + "union:" + System.nanoTime();
        if (!keys.isEmpty()) {
            stringRedisTemplate.opsForHyperLogLog().union(destKey, keys.toArray(new String[0]));
        }
        Long uv = stringRedisTemplate.opsForHyperLogLog().size(destKey);
        stringRedisTemplate.delete(destKey);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("begin", beginDate.toString());
        result.put("end", endDate.toString());
        result.put("uv", uv);
        return Result.ok(result);
    }
}
