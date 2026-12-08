/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.dashboard.dto.DashboardStatusDistributionDTO
 *  com.vijayalaxmigears.managementsystem.dashboard.dto.DashboardSummaryDTO
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO
 *  com.vijayalaxmigears.managementsystem.job.enums.JobStatus
 *  com.vijayalaxmigears.managementsystem.production.enums.JobProductionStatus
 *  org.assertj.core.api.Assertions
 *  org.assertj.core.api.ObjectAssert
 *  org.assertj.core.api.ThrowingConsumer
 *  org.junit.jupiter.api.Test
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.dashboard.dto.DashboardStatusDistributionDTO;
import com.vijayalaxmigears.managementsystem.dashboard.dto.DashboardSummaryDTO;
import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import com.vijayalaxmigears.managementsystem.production.enums.JobProductionStatus;
import java.math.BigDecimal;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.ObjectAssert;
import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;

class DashboardIntegrationTests
extends IntegrationTestSupport {
    DashboardIntegrationTests() {
    }

    @Test
    void dashboardSeparatesDraftsFromRegisteredJobsAndFiltersProductionStatus() {
        this.createDraftJob(this.createCustomer("Dashboard Draft Customer"));
        Job registered = this.createDraftJob(this.createCustomer("Dashboard Registered Customer"));
        Item item = this.createItem(registered, "Dashboard Gear", GearType.SPUR, 2, "1000.00");
        ProcessMaster turning = this.processMaster("Test Dashboard Turning");
        this.planProcesses(item.getId(), turning);
        this.register(registered);
        DashboardSummaryDTO summary = this.dashboardService.getSummary();
        Assertions.assertThat((long)summary.getTotalJobs()).isEqualTo(2L);
        Assertions.assertThat((long)summary.getDraftJobs()).isEqualTo(1L);
        Assertions.assertThat((long)summary.getPendingJobs()).isEqualTo(1L);
        Assertions.assertThat((long)summary.getTotalCustomers()).isEqualTo(2L);
        Assertions.assertThat((long)summary.getTotalItems()).isEqualTo(1L);
        Assertions.assertThat((BigDecimal)summary.getTotalPricedValue()).isEqualByComparingTo("2000.00");
        Assertions.assertThat((BigDecimal)summary.getTotalOutstanding()).isEqualByComparingTo("2000.00");
        Assertions.assertThat((long)summary.getUpcomingDeliveries()).isZero();
        List<JobResponseDTO> drafts = this.dashboardService.getDraftJobs();
        Assertions.assertThat(drafts).singleElement().satisfies(draft -> {
            Assertions.assertThat(draft.getStatus()).isEqualTo(JobStatus.DRAFT);
            Assertions.assertThat(draft.getProductionStatus()).isEqualTo(JobProductionStatus.DRAFT);
        });
        List<JobResponseDTO> notStarted = this.dashboardService.getJobs(JobProductionStatus.NOT_STARTED);
        Assertions.assertThat(notStarted).singleElement().satisfies(job -> {
            Assertions.assertThat(job.getId()).isEqualTo(registered.getId());
            Assertions.assertThat(job.getProductionStatus()).isEqualTo(JobProductionStatus.NOT_STARTED);
        });
        Assertions.assertThat(this.dashboardService.getUpcomingDeliveries(30)).extracting(JobResponseDTO::getId).contains(registered.getId());
        DashboardStatusDistributionDTO distribution = this.dashboardService.getStatusDistribution();
        Assertions.assertThat((Long)((Long)distribution.getJobStatusCounts().get(JobStatus.DRAFT))).isEqualTo(1L);
        Assertions.assertThat((Long)((Long)distribution.getJobStatusCounts().get(JobStatus.PENDING))).isEqualTo(1L);
        Assertions.assertThat((Long)((Long)distribution.getProductionStatusCounts().get(JobProductionStatus.DRAFT))).isEqualTo(1L);
        Assertions.assertThat((Long)((Long)distribution.getProductionStatusCounts().get(JobProductionStatus.NOT_STARTED))).isEqualTo(1L);
    }
}

