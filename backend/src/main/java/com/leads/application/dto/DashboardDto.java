package com.leads.application.dto;

public record DashboardDto(
        long totalLeads,
        long totalLotes,
        long lotesProcessados,
        double taxaErroMedia
) {
}
