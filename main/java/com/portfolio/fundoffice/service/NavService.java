package com.portfolio.fundoffice.service;

import com.portfolio.fundoffice.domain.fund.Fund;
import com.portfolio.fundoffice.domain.fund.FundNav;
import com.portfolio.fundoffice.repository.FundNavRepository;
import com.portfolio.fundoffice.repository.FundRepository;
import com.portfolio.fundoffice.strategy.nav.NavProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** MVP 2: 기준가 관리 — NavProvider 적재(NAV_LOAD) + 확정(NAV_FIX) */
@Service
public class NavService {

    private final NavProvider navProvider;
    private final FundRepository fundRepository;
    private final FundNavRepository navRepository;

    public NavService(NavProvider navProvider, FundRepository fundRepository,
                      FundNavRepository navRepository) {
        this.navProvider = navProvider;
        this.fundRepository = fundRepository;
        this.navRepository = navRepository;
    }

    /** NAV_LOAD — 제공자에서 받아 미확정 상태로 적재. 이미 있으면 스킵(멱등) */
    @Transactional
    public int load(LocalDate baseDate) {
        Map<String, Fund> fundsByCode = fundRepository.findAll().stream()
                .collect(Collectors.toMap(Fund::getFundCode, Function.identity()));

        int loaded = 0;
        for (var quote : navProvider.fetch(baseDate)) {
            Fund fund = fundsByCode.get(quote.fundCode());
            if (fund == null) continue;
            if (navRepository.findByFundIdAndBaseDate(fund.getId(), baseDate).isPresent()) continue;
            navRepository.save(FundNav.builder()
                    .fund(fund).baseDate(baseDate).navPrice(quote.navPrice())
                    .sourceCode(navProvider.sourceCode()).fixedYn(false).build());
            loaded++;
        }
        return loaded;
    }

    /** NAV_FIX — 대상일 미확정 기준가 일괄 확정 */
    @Transactional
    public int fix(LocalDate baseDate) {
        var targets = navRepository.findByBaseDateAndFixedYnFalse(baseDate);
        targets.forEach(FundNav::fix);
        return targets.size();
    }
}
