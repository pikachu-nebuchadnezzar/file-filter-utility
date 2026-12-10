package com.example;

import java.math.BigDecimal;

public class NumberStats {

    private long count;
    private BigDecimal max;
    private BigDecimal min;
    private BigDecimal sum = BigDecimal.ZERO;

    public void add(BigDecimal value) {
        count++;
        if (min == null || value.compareTo(min) < 0) min = value;
        if (max == null || value.compareTo(max) > 0) max = value;
        sum = sum.add(value);
    }

    public long getCount() {
        return count;
    }

    public BigDecimal getMin() {
        return min;
    }

    public BigDecimal getMax() {
        return max;
    }

    public BigDecimal getSum() {
        return sum;
    }
}
