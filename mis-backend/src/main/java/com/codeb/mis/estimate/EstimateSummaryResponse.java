package com.codeb.mis.estimate;

public record EstimateSummaryResponse(
        long totalEstimates,
        long activeEstimates,
        long inactiveEstimates
) {
}
