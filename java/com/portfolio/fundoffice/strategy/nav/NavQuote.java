package com.portfolio.fundoffice.strategy.nav;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NavQuote(String fundCode, LocalDate baseDate, BigDecimal navPrice) {}
