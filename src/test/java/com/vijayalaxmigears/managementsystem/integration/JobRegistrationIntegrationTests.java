/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.customer.Customer
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO
 *  com.vijayalaxmigears.managementsystem.job.enums.JobStatus
 *  com.vijayalaxmigears.managementsystem.job.exception.InvalidJobOperationException
 *  org.assertj.core.api.AbstractThrowableAssert
 *  org.assertj.core.api.Assertions
 *  org.junit.jupiter.api.Test
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.customer.Customer;
import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import com.vijayalaxmigears.managementsystem.job.exception.InvalidJobOperationException;
import java.time.LocalDate;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class JobRegistrationIntegrationTests
extends IntegrationTestSupport {
    JobRegistrationIntegrationTests() {
    }

    @Test
    void draftHasNoOfficialNumberAndRegistrationIsRejectedWithoutItems() {
        Customer customer = this.createCustomer("Registration Customer");
        Job draft = this.createDraftJob(customer);
        Assertions.assertThat((Comparable)draft.getStatus()).isEqualTo((Object)JobStatus.DRAFT);
        Assertions.assertThat((String)draft.getJobNumber()).isNull();
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.jobService.registerJob(draft.getId())).isInstanceOf(InvalidJobOperationException.class)).hasMessageContaining("At least one Item");
    }

    @Test
    void registrationRejectsItemsWithoutPlannedProcesses() {
        Job draft = this.createDraftJob(this.createCustomer("No Process Customer"));
        Item item = this.createItem(draft, "Unplanned Gear", GearType.SPUR, 2, "1250.00");
        Assertions.assertThat((Long)item.getId()).isNotNull();
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.jobService.registerJob(draft.getId())).isInstanceOf(InvalidJobOperationException.class)).hasMessageContaining("at least one planned process");
    }

    @Test
    void registrationAssignsOfficialJobNumberAndStartsPendingLifecycle() {
        Customer customer = this.createCustomer("Successful Registration Customer");
        Job draft = this.createDraftJob(customer);
        Item item = this.createItem(draft, "Registered Gear", GearType.HELICAL, 3, "1500.00");
        ProcessMaster hobbing = this.processMaster("Test Registration Hobbing");
        this.planProcesses(item.getId(), hobbing);
        JobResponseDTO response = this.jobService.registerJob(draft.getId());
        Job persisted = this.jobRepository.findById(draft.getId()).orElseThrow();
        Assertions.assertThat((Comparable)response.getStatus()).isEqualTo((Object)JobStatus.PENDING);
        Assertions.assertThat((String)response.getJobNumber()).matches((CharSequence)"JOB-\\d{4}-\\d{4,}");
        Assertions.assertThat((Comparable)persisted.getStatus()).isEqualTo((Object)JobStatus.PENDING);
        Assertions.assertThat((String)persisted.getJobNumber()).isEqualTo(response.getJobNumber());
        Assertions.assertThat(this.customerRepository.findById(customer.getId()).orElseThrow().getLastJobDate()).isEqualTo(persisted.getJobDate());
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.jobService.registerJob(draft.getId())).isInstanceOf(InvalidJobOperationException.class)).hasMessageContaining("Only draft Jobs");
    }
}

