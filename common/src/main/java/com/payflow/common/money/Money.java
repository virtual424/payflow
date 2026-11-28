package com.payflow.common.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

	private static final Integer SCALE = 2;
	private static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

	private static BigDecimal of(String amount) {
		return BigDecimal.valueOf(Double.parseDouble(amount)).setScale(SCALE, ROUNDING);
	}
}
