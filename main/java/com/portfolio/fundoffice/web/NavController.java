package com.portfolio.fundoffice.web;

import com.portfolio.fundoffice.service.NavService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

/** MVP 2: 기준가 관리 API — 배치 외 수동 트리거(운영자 화면용) */
@RestController
@RequestMapping("/api/navs")
public class NavController {

    private final NavService navService;

    public NavController(NavService navService) {
        this.navService = navService;
    }

    @PostMapping("/load")
    public Map<String, Object> load(@RequestParam LocalDate baseDate) {
        return Map.of("loaded", navService.load(baseDate));
    }

    @PostMapping("/fix")
    public Map<String, Object> fix(@RequestParam LocalDate baseDate) {
        return Map.of("fixed", navService.fix(baseDate));
    }
}
