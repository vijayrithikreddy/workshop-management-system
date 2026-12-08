/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.customer.Customer
 *  com.vijayalaxmigears.managementsystem.customer.CustomerRepository
 *  com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus
 *  com.vijayalaxmigears.managementsystem.customer.enums.CustomerType
 *  com.vijayalaxmigears.managementsystem.dashboard.DashboardService
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.ItemRepository
 *  com.vijayalaxmigears.managementsystem.item.ItemService
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus
 *  com.vijayalaxmigears.managementsystem.item.enums.MaterialType
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.ItemAttachmentService
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.ItemProcessRepository
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.ItemProcessService
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessBulkRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessEntryDTO
 *  com.vijayalaxmigears.managementsystem.item.itemspecification.ItemSpecificationService
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMasterRepository
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.SpecificationTemplateService
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  com.vijayalaxmigears.managementsystem.job.JobRepository
 *  com.vijayalaxmigears.managementsystem.job.JobService
 *  com.vijayalaxmigears.managementsystem.job.dto.JobRequestDTO
 *  com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO
 *  com.vijayalaxmigears.managementsystem.payment.CustomerPaymentService
 *  com.vijayalaxmigears.managementsystem.pricing.DiscountAuditRepository
 *  com.vijayalaxmigears.managementsystem.pricing.JobPricingService
 *  com.vijayalaxmigears.managementsystem.production.ProductionStatusService
 *  com.vijayalaxmigears.managementsystem.vendor.Vendor
 *  com.vijayalaxmigears.managementsystem.vendor.VendorRepository
 *  com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.boot.test.context.SpringBootTest
 *  org.springframework.test.context.ActiveProfiles
 *  org.springframework.transaction.annotation.Transactional
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.customer.Customer;
import com.vijayalaxmigears.managementsystem.customer.CustomerRepository;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import com.vijayalaxmigears.managementsystem.dashboard.DashboardService;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.ItemRepository;
import com.vijayalaxmigears.managementsystem.item.ItemService;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.ItemAttachmentService;
import com.vijayalaxmigears.managementsystem.item.itemprocess.ItemProcessRepository;
import com.vijayalaxmigears.managementsystem.item.itemprocess.ItemProcessService;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessBulkRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.PlannedProcessEntryDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.ItemSpecificationService;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMasterRepository;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.SpecificationTemplateService;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.JobRepository;
import com.vijayalaxmigears.managementsystem.job.JobService;
import com.vijayalaxmigears.managementsystem.job.dto.JobRequestDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.payment.CustomerPaymentService;
import com.vijayalaxmigears.managementsystem.pricing.DiscountAuditRepository;
import com.vijayalaxmigears.managementsystem.pricing.JobPricingService;
import com.vijayalaxmigears.managementsystem.production.ProductionStatusService;
import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import com.vijayalaxmigears.managementsystem.vendor.VendorRepository;
import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles(value={"test"})
@Transactional
public abstract class IntegrationTestSupport {
    private static final AtomicInteger MOBILE_SEQUENCE = new AtomicInteger(1);
    @Autowired
    protected CustomerRepository customerRepository;
    @Autowired
    protected JobRepository jobRepository;
    @Autowired
    protected JobService jobService;
    @Autowired
    protected ItemRepository itemRepository;
    @Autowired
    protected ItemProcessRepository itemProcessRepository;
    @Autowired
    protected ItemProcessService itemProcessService;
    @Autowired
    protected ProcessMasterRepository processMasterRepository;
    @Autowired
    protected VendorRepository vendorRepository;
    @Autowired
    protected ItemService itemService;
    @Autowired
    protected ProductionStatusService productionStatusService;
    @Autowired
    protected JobPricingService pricingService;
    @Autowired
    protected DiscountAuditRepository discountAuditRepository;
    @Autowired
    protected CustomerPaymentService paymentService;
    @Autowired
    protected SpecificationTemplateService templateService;
    @Autowired
    protected ItemSpecificationService specificationService;
    @Autowired
    protected ItemAttachmentService attachmentService;
    @Autowired
    protected DashboardService dashboardService;

    protected Customer createCustomer(String name) {
        Customer customer = Customer.builder().customerType(CustomerType.INDIVIDUAL).name(name).mobileNumber(this.nextMobile()).status(CustomerStatus.ACTIVE).build();
        return this.customerRepository.save(customer);
    }

    protected Job createDraftJob(Customer customer) {
        LocalDate today = LocalDate.now();
        JobResponseDTO response = this.jobService.createDraft(JobRequestDTO.builder().customerId(customer.getId()).jobDate(today).expectedDeliveryDate(today.plusDays(15L)).build());
        return this.jobRepository.findById(response.getId()).orElseThrow();
    }

    protected Item createItem(Job job, String name, GearType gearType, int quantity, String unitPrice) {
        Item item = Item.builder().job(job).itemName(name).gearType(gearType).quantity(Integer.valueOf(quantity)).unitPrice(new BigDecimal(unitPrice)).materialType(MaterialType.EN8).inspectionStatus(InspectionStatus.PENDING).build();
        return this.itemRepository.save(item);
    }

    protected ProcessMaster processMaster(String name) {
        return this.processMasterRepository.findByProcessNameIgnoreCase(name).orElseGet(() -> {
            ProcessMaster process = new ProcessMaster();
            process.setProcessName(name);
            process.setDisplayOrder(Integer.valueOf(900));
            process.setActive(true);
            return this.processMasterRepository.save(process);
        });
    }

    protected void planProcesses(Long itemId, ProcessMaster ... masters) {
        PlannedProcessBulkRequestDTO request = PlannedProcessBulkRequestDTO.builder().processes(Arrays.stream(masters).map(master -> PlannedProcessEntryDTO.builder().processMasterId(master.getId()).build()).toList()).build();
        this.itemProcessService.savePlannedProcesses(itemId, request);
    }

    protected Job register(Job job) {
        this.jobService.registerJob(job.getId());
        return this.jobRepository.findById(job.getId()).orElseThrow();
    }

    protected Vendor createVendor(String shopName) {
        Vendor vendor = new Vendor();
        vendor.setShopName(shopName);
        vendor.setContactNumber(this.nextMobile());
        vendor.setStatus(VendorStatus.ACTIVE);
        return this.vendorRepository.save(vendor);
    }

    private String nextMobile() {
        return "9" + String.format("%09d", MOBILE_SEQUENCE.getAndIncrement());
    }
}

