/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  com.vijayalaxmigears.managementsystem.payment.dto.CustomerPaymentRequestDTO
 *  com.vijayalaxmigears.managementsystem.payment.dto.CustomerPaymentResponseDTO
 *  com.vijayalaxmigears.managementsystem.payment.enums.PaymentMethod
 *  com.vijayalaxmigears.managementsystem.payment.exception.InvalidPaymentOperationException
 *  com.vijayalaxmigears.managementsystem.pricing.dto.DiscountAuditResponseDTO
 *  com.vijayalaxmigears.managementsystem.pricing.dto.DiscountRequestDTO
 *  com.vijayalaxmigears.managementsystem.pricing.dto.JobPricingDTO
 *  com.vijayalaxmigears.managementsystem.pricing.exception.DiscountNotAuthorizedException
 *  com.vijayalaxmigears.managementsystem.pricing.exception.InvalidPricingOperationException
 *  org.assertj.core.api.AbstractThrowableAssert
 *  org.assertj.core.api.Assertions
 *  org.junit.jupiter.api.Test
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.payment.dto.CustomerPaymentRequestDTO;
import com.vijayalaxmigears.managementsystem.payment.dto.CustomerPaymentResponseDTO;
import com.vijayalaxmigears.managementsystem.payment.enums.PaymentMethod;
import com.vijayalaxmigears.managementsystem.payment.exception.InvalidPaymentOperationException;
import com.vijayalaxmigears.managementsystem.pricing.dto.DiscountAuditResponseDTO;
import com.vijayalaxmigears.managementsystem.pricing.dto.DiscountRequestDTO;
import com.vijayalaxmigears.managementsystem.pricing.dto.JobPricingDTO;
import com.vijayalaxmigears.managementsystem.pricing.exception.DiscountNotAuthorizedException;
import com.vijayalaxmigears.managementsystem.pricing.exception.InvalidPricingOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class PricingPaymentIntegrationTests
extends IntegrationTestSupport {
    private static final String VALID_TOKEN = "test-discount-token";

    PricingPaymentIntegrationTests() {
    }

    @Test
    void discountRequiresAuthorizationAndWritesAuditTrail() {
        Job job = this.registeredPricedJob(2, "1000.00");
        JobPricingDTO initial = this.pricingService.getPricing(job.getId());
        Assertions.assertThat((BigDecimal)initial.getItemsTotal()).isEqualByComparingTo("2000.00");
        Assertions.assertThat((BigDecimal)initial.getDiscountAmount()).isEqualByComparingTo("0.00");
        Assertions.assertThat((BigDecimal)initial.getNetAmount()).isEqualByComparingTo("2000.00");
        Assertions.assertThatThrownBy(() -> this.pricingService.applyDiscount(job.getId(), this.discount("250.00", "Cashier"), "wrong-token")).isInstanceOf(DiscountNotAuthorizedException.class);
        Assertions.assertThatThrownBy(() -> this.pricingService.applyDiscount(job.getId(), this.discount("250.00", "Cashier"), null)).isInstanceOf(DiscountNotAuthorizedException.class);
        Assertions.assertThat((List)this.pricingService.getDiscountAudits(job.getId())).isEmpty();
        JobPricingDTO discounted = this.pricingService.applyDiscount(job.getId(), this.discount("250.50", "Cashier"), VALID_TOKEN);
        Assertions.assertThat((BigDecimal)discounted.getDiscountAmount()).isEqualByComparingTo("250.50");
        Assertions.assertThat((BigDecimal)discounted.getNetAmount()).isEqualByComparingTo("1749.50");
        JobPricingDTO updated = this.pricingService.applyDiscount(job.getId(), this.discount("300.00", "Owner"), VALID_TOKEN);
        Assertions.assertThat((BigDecimal)updated.getDiscountAmount()).isEqualByComparingTo("300.00");
        Assertions.assertThat((BigDecimal)updated.getNetAmount()).isEqualByComparingTo("1700.00");
        List<DiscountAuditResponseDTO> audits = this.pricingService.getDiscountAudits(job.getId());
        Assertions.assertThat(audits).hasSize(2);
        Assertions.assertThat(audits).extracting(DiscountAuditResponseDTO::getNewAmount).anySatisfy(amount -> Assertions.assertThat(amount).isEqualByComparingTo("300.00"));
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.pricingService.applyDiscount(job.getId(), this.discount("2500.00", "Cashier"), VALID_TOKEN)).isInstanceOf(InvalidPricingOperationException.class)).hasMessageContaining("cannot exceed");
        Assertions.assertThat((BigDecimal)this.pricingService.getPricing(job.getId()).getDiscountAmount()).isEqualByComparingTo("300.00");
    }

    @Test
    void paymentsReduceBalanceAndAreIncludedInPricingInformation() {
        Job job = this.registeredPricedJob(2, "1000.00");
        this.pricingService.applyDiscount(job.getId(), this.discount("300.00", "Owner"), VALID_TOKEN);
        CustomerPaymentResponseDTO advance = this.paymentService.addPayment(job.getId(), this.payment("500.00", PaymentMethod.UPI, "ADVANCE-1"));
        CustomerPaymentResponseDTO balance = this.paymentService.addPayment(job.getId(), this.payment("250.50", PaymentMethod.CASH, null));
        Assertions.assertThat((Long)advance.getId()).isNotNull();
        Assertions.assertThat((BigDecimal)balance.getAmount()).isEqualByComparingTo("250.50");
        JobPricingDTO pricing = this.pricingService.getPricing(job.getId());
        Assertions.assertThat((int)pricing.getPaymentCount()).isEqualTo(2);
        Assertions.assertThat((BigDecimal)pricing.getTotalPaid()).isEqualByComparingTo("750.50");
        Assertions.assertThat((BigDecimal)pricing.getBalanceDue()).isEqualByComparingTo("949.50");
        Map summary = this.jobService.getPricingInformation(job.getId());
        Assertions.assertThat((BigDecimal)((BigDecimal)summary.get("itemsTotal"))).isEqualByComparingTo("2000.00");
        Assertions.assertThat((BigDecimal)((BigDecimal)summary.get("discountAmount"))).isEqualByComparingTo("300.00");
        Assertions.assertThat((BigDecimal)((BigDecimal)summary.get("netAmount"))).isEqualByComparingTo("1700.00");
        Assertions.assertThat((BigDecimal)((BigDecimal)summary.get("totalPaid"))).isEqualByComparingTo("750.50");
        Assertions.assertThat((BigDecimal)((BigDecimal)summary.get("balanceDue"))).isEqualByComparingTo("949.50");
        Assertions.assertThat((List)this.paymentService.getPayments(job.getId())).hasSize(2);
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.paymentService.addPayment(job.getId(), this.payment("0.00", PaymentMethod.CASH, null))).isInstanceOf(InvalidPaymentOperationException.class)).hasMessageContaining("greater than zero");
    }

    private Job registeredPricedJob(int quantity, String unitPrice) {
        Job draft = this.createDraftJob(this.createCustomer("Pricing Customer"));
        Item item = this.createItem(draft, "Priced Gear", GearType.SPUR, quantity, unitPrice);
        ProcessMaster turning = this.processMaster("Test Pricing Turning");
        this.planProcesses(item.getId(), turning);
        return this.register(draft);
    }

    private DiscountRequestDTO discount(String amount, String appliedBy) {
        return DiscountRequestDTO.builder().amount(new BigDecimal(amount)).appliedBy(appliedBy).reason("Integration test discount").build();
    }

    private CustomerPaymentRequestDTO payment(String amount, PaymentMethod method, String reference) {
        return CustomerPaymentRequestDTO.builder().amount(new BigDecimal(amount)).paymentDate(LocalDate.now()).paymentMethod(method).transactionReference(reference).build();
    }
}

