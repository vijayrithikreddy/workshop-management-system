/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.dto.ItemInspectionUpdateDTO
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.AddToFlowRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessResponseDTO
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessBulkRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessEntryDTO
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ProcessStatus
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.exception.InvalidProductionFlowOperationException
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO
 *  com.vijayalaxmigears.managementsystem.production.dto.ItemProductionStatusDTO
 *  com.vijayalaxmigears.managementsystem.production.dto.JobProductionOverviewDTO
 *  com.vijayalaxmigears.managementsystem.production.enums.ItemProductionStatus
 *  com.vijayalaxmigears.managementsystem.production.enums.JobProductionStatus
 *  com.vijayalaxmigears.managementsystem.vendor.Vendor
 *  org.assertj.core.api.AbstractThrowableAssert
 *  org.assertj.core.api.Assertions
 *  org.junit.jupiter.api.Test
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.dto.ItemInspectionUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.AddToFlowRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessBulkRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessEntryDTO;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ProcessStatus;
import com.vijayalaxmigears.managementsystem.item.itemprocess.exception.InvalidProductionFlowOperationException;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.production.dto.ItemProductionStatusDTO;
import com.vijayalaxmigears.managementsystem.production.dto.JobProductionOverviewDTO;
import com.vijayalaxmigears.managementsystem.production.enums.ItemProductionStatus;
import com.vijayalaxmigears.managementsystem.production.enums.JobProductionStatus;
import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import java.time.LocalDateTime;
import java.util.List;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class ProductionFlowIntegrationTests
extends IntegrationTestSupport {
    ProductionFlowIntegrationTests() {
    }

    @Test
    void addingProcessToFlowCompletesPreviousAndKeepsOneActiveProcess() {
        CustomerContext context = this.draftJobWithItem("Flow Auto Completion");
        ProcessMaster cutting = this.processMaster("Test Cutting");
        ProcessMaster turning = this.processMaster("Test Turning");
        ProcessMaster grinding = this.processMaster("Test Grinding");
        this.planProcesses(context.item().getId(), cutting, turning, grinding);
        this.register(context.job());
        ItemProcessResponseDTO first = this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(cutting, ExecutionType.IN_HOUSE, null));
        Assertions.assertThat((Integer)first.getActualSequence()).isEqualTo(1);
        Assertions.assertThat((Comparable)first.getStatus()).isEqualTo((Object)ProcessStatus.IN_PROGRESS);
        Assertions.assertThat((boolean)first.isAddedToFlow()).isTrue();
        Vendor vendor = this.createVendor("Flow Vendor");
        ItemProcessResponseDTO second = this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(turning, ExecutionType.OUTSIDE, vendor.getId()));
        ItemProcessResponseDTO completedFirst = this.itemProcessService.getActualFlow(context.item().getId()).stream().filter(process -> process.getId().equals(first.getId())).findFirst().orElseThrow();
        Assertions.assertThat((Comparable)completedFirst.getStatus()).isEqualTo((Object)ProcessStatus.COMPLETED);
        Assertions.assertThat((LocalDateTime)completedFirst.getCompletedAt()).isNotNull();
        Assertions.assertThat((Integer)second.getActualSequence()).isEqualTo(2);
        Assertions.assertThat((Comparable)second.getStatus()).isEqualTo((Object)ProcessStatus.IN_PROGRESS);
        Assertions.assertThat((Long)second.getVendorId()).isEqualTo((Object)vendor.getId());
        ItemProcessResponseDTO completedSecond = this.itemProcessService.completeCurrentProcess(context.item().getId());
        Assertions.assertThat((Comparable)completedSecond.getStatus()).isEqualTo((Object)ProcessStatus.COMPLETED);
        Assertions.assertThat((LocalDateTime)completedSecond.getCompletedAt()).isNotNull();
        ItemProcessResponseDTO third = this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(grinding, ExecutionType.IN_HOUSE, null));
        Assertions.assertThat((Integer)third.getActualSequence()).isEqualTo(3);
        Assertions.assertThat((Comparable)third.getStatus()).isEqualTo((Object)ProcessStatus.IN_PROGRESS);
        long activeProcesses = this.itemProcessService.getActualFlow(context.item().getId()).stream().filter(process -> process.getStatus() == ProcessStatus.IN_PROGRESS).count();
        Assertions.assertThat((long)activeProcesses).isEqualTo(1L);
    }

    @Test
    void flowRejectsInvalidVendorAssignmentsAndUnplannedProcesses() {
        CustomerContext context = this.draftJobWithItem("Flow Vendor Rules");
        ProcessMaster inHouse = this.processMaster("Test In House");
        ProcessMaster outside = this.processMaster("Test Outside");
        this.planProcesses(context.item().getId(), inHouse, outside);
        this.register(context.job());
        Vendor vendor = this.createVendor("Validation Vendor");
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(outside, ExecutionType.OUTSIDE, null))).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("vendor is required");
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(inHouse, ExecutionType.IN_HOUSE, vendor.getId()))).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("cannot have an assigned vendor");
        ProcessMaster unplanned = this.processMaster("Test Never Planned");
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(unplanned, ExecutionType.IN_HOUSE, null))).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("has not been planned");
        this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(inHouse, ExecutionType.IN_HOUSE, null));
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.addToFlow(context.item().getId(), this.flowRequest(inHouse, ExecutionType.IN_HOUSE, null))).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("already been added");
    }

    @Test
    void plannedProcessesAreLockedAfterRegistrationAndFlowRequiresRegistration() {
        Job draft = this.createDraftJob(this.createCustomer("Draft Flow Customer"));
        Item item = this.createItem(draft, "Draft Gear", GearType.SPUR, 1, "500.00");
        ProcessMaster cutting = this.processMaster("Test Draft Cutting");
        ProcessMaster turning = this.processMaster("Test Draft Turning");
        this.planProcesses(item.getId(), cutting);
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.addToFlow(item.getId(), this.flowRequest(cutting, ExecutionType.IN_HOUSE, null))).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("Register the Job");
        PlannedProcessBulkRequestDTO duplicateRequest = PlannedProcessBulkRequestDTO.builder().processes(List.of(PlannedProcessEntryDTO.builder().processMasterId(cutting.getId()).build(), PlannedProcessEntryDTO.builder().processMasterId(cutting.getId()).build())).build();
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.savePlannedProcesses(item.getId(), duplicateRequest)).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("only be planned once");
        this.register(draft);
        PlannedProcessBulkRequestDTO lockedRequest = PlannedProcessBulkRequestDTO.builder().processes(List.of(PlannedProcessEntryDTO.builder().processMasterId(cutting.getId()).build(), PlannedProcessEntryDTO.builder().processMasterId(turning.getId()).build())).build();
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.itemProcessService.savePlannedProcesses(item.getId(), lockedRequest)).isInstanceOf(InvalidProductionFlowOperationException.class)).hasMessageContaining("DRAFT status");
    }

    @Test
    void jobProductionStatusTracksEveryItemAndInspection() {
        Job job = this.createDraftJob(this.createCustomer("Production Status Customer"));
        Item firstItem = this.createItem(job, "First Production Gear", GearType.SPUR, 1, "1000.00");
        Item secondItem = this.createItem(job, "Second Production Gear", GearType.HELICAL, 1, "2000.00");
        ProcessMaster cutting = this.processMaster("Test Status Cutting");
        ProcessMaster grinding = this.processMaster("Test Status Grinding");
        this.planProcesses(firstItem.getId(), cutting);
        this.planProcesses(secondItem.getId(), grinding);
        Job registered = this.register(job);
        this.itemProcessService.addToFlow(firstItem.getId(), this.flowRequest(cutting, ExecutionType.IN_HOUSE, null));
        this.itemProcessService.completeCurrentProcess(firstItem.getId());
        ItemProductionStatusDTO firstStatus = this.productionStatusService.getItemStatus(firstItem.getId());
        Assertions.assertThat((Comparable)firstStatus.getStatus()).isEqualTo((Object)ItemProductionStatus.AWAITING_INSPECTION);
        Assertions.assertThat((int)firstStatus.getCompletedProcesses()).isEqualTo(1);
        JobProductionOverviewDTO afterFirstItem = this.productionStatusService.getJobOverview(registered.getId());
        Assertions.assertThat((int)afterFirstItem.getReadyItems()).isZero();
        Assertions.assertThat((int)afterFirstItem.getAwaitingInspectionItems()).isEqualTo(1);
        Assertions.assertThat((Comparable)afterFirstItem.getProductionStatus()).isEqualTo((Object)JobProductionStatus.IN_PROGRESS);
        this.itemService.updateItemInspection(firstItem.getId(), ItemInspectionUpdateDTO.builder().inspectionStatus(InspectionStatus.PASSED).inspectedBy("Inspector One").build());
        JobProductionOverviewDTO oneOfTwoReady = this.productionStatusService.getJobOverview(registered.getId());
        Assertions.assertThat((int)oneOfTwoReady.getReadyItems()).isEqualTo(1);
        Assertions.assertThat((Comparable)oneOfTwoReady.getProductionStatus()).isEqualTo((Object)JobProductionStatus.PARTIALLY_COMPLETED);
        this.itemProcessService.addToFlow(secondItem.getId(), this.flowRequest(grinding, ExecutionType.IN_HOUSE, null));
        this.itemProcessService.completeCurrentProcess(secondItem.getId());
        this.itemService.updateItemInspection(secondItem.getId(), ItemInspectionUpdateDTO.builder().inspectionStatus(InspectionStatus.PASSED).inspectedBy("Inspector Two").build());
        JobProductionOverviewDTO completed = this.productionStatusService.getJobOverview(registered.getId());
        Assertions.assertThat((int)completed.getTotalItems()).isEqualTo(2);
        Assertions.assertThat((int)completed.getReadyItems()).isEqualTo(2);
        Assertions.assertThat((int)completed.getCompletedProcesses()).isEqualTo(2);
        Assertions.assertThat((int)completed.getProgressPercentage()).isEqualTo(100);
        Assertions.assertThat((Comparable)completed.getProductionStatus()).isEqualTo((Object)JobProductionStatus.COMPLETED);
        JobResponseDTO jobResponse = this.jobService.getJobById(registered.getId());
        Assertions.assertThat((Comparable)jobResponse.getProductionStatus()).isEqualTo((Object)JobProductionStatus.COMPLETED);
        Assertions.assertThat((Integer)jobResponse.getProductionProgressPercentage()).isEqualTo(100);
    }

    private CustomerContext draftJobWithItem(String customerName) {
        Job job = this.createDraftJob(this.createCustomer(customerName));
        Item item = this.createItem(job, "Flow Gear", GearType.SPUR, 1, "750.00");
        return new CustomerContext(job, item);
    }

    private AddToFlowRequestDTO flowRequest(ProcessMaster master, ExecutionType executionType, Long vendorId) {
        return AddToFlowRequestDTO.builder().processMasterId(master.getId()).executionType(executionType).vendorId(vendorId).build();
    }

    private record CustomerContext(Job job, Item item) {
    }
}

