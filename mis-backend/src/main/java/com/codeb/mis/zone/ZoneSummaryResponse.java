package com.codeb.mis.zone;

public record ZoneSummaryResponse(
        long totalGroups,
        long totalChains,
        long totalBrands,
        long totalZones
) {
}
