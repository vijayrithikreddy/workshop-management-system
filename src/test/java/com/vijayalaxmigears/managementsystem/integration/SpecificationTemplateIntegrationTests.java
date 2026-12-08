/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.itemspecification.dto.BulkSpecificationEntryDTO
 *  com.vijayalaxmigears.managementsystem.item.itemspecification.dto.BulkSpecificationRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationResponseDTO
 *  com.vijayalaxmigears.managementsystem.item.itemspecification.exception.InvalidItemSpecificationOperationException
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.ApplySpecificationTemplateRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateFieldRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateResponseDTO
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.enums.TemplateFieldInputType
 *  com.vijayalaxmigears.managementsystem.item.specificationtemplate.exception.DuplicateSpecificationTemplateException
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  org.assertj.core.api.AbstractThrowableAssert
 *  org.assertj.core.api.Assertions
 *  org.assertj.core.api.ObjectAssert
 *  org.assertj.core.api.ThrowingConsumer
 *  org.junit.jupiter.api.Test
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.BulkSpecificationEntryDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.BulkSpecificationRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.exception.InvalidItemSpecificationOperationException;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.ApplySpecificationTemplateRequestDTO;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateFieldRequestDTO;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateRequestDTO;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.dto.SpecificationTemplateResponseDTO;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.enums.TemplateFieldInputType;
import com.vijayalaxmigears.managementsystem.item.specificationtemplate.exception.DuplicateSpecificationTemplateException;
import com.vijayalaxmigears.managementsystem.job.Job;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.ObjectAssert;
import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;

class SpecificationTemplateIntegrationTests
extends IntegrationTestSupport {
    SpecificationTemplateIntegrationTests() {
    }

    @Test
    void templateApplicationWritesOnlySuppliedValuesAndCanOverwrite() {
        Item item = this.draftItem("Template Apply Gear", GearType.SPUR);
        SpecificationTemplateResponseDTO template = this.createSpurTemplate();
        List<ItemSpecificationResponseDTO> firstApplication = this.specificationService.applyTemplate(item.getId(), ApplySpecificationTemplateRequestDTO.builder().templateId(template.getId()).values(Map.of("Module", "2.5", "Material", "   ")).build());
        Assertions.assertThat((List)firstApplication).hasSize(1);
        Assertions.assertThat((String)((ItemSpecificationResponseDTO)firstApplication.getFirst()).getParameterName()).isEqualTo("Module");
        Assertions.assertThat((String)((ItemSpecificationResponseDTO)firstApplication.getFirst()).getParameterValue()).isEqualTo("2.5");
        Assertions.assertThat((String)((ItemSpecificationResponseDTO)firstApplication.getFirst()).getUnit()).isEqualTo("mm");
        this.specificationService.applyTemplate(item.getId(), ApplySpecificationTemplateRequestDTO.builder().templateId(template.getId()).overwriteExisting(false).values(Map.of("Module", "9.9")).build());
        List<ItemSpecificationResponseDTO> existing = this.specificationService.getSpecifications(item.getId());
        Assertions.assertThat(existing).singleElement().satisfies(specification -> {
            Assertions.assertThat(specification.getParameterName()).isEqualTo("Module");
            Assertions.assertThat(specification.getParameterValue()).isEqualTo("2.5");
        });
        List<ItemSpecificationResponseDTO> overwritten = this.specificationService.applyTemplate(item.getId(), ApplySpecificationTemplateRequestDTO.builder().templateId(template.getId()).overwriteExisting(true).values(Map.of("Module", "3.0", "Material", "EN8")).build());
        Assertions.assertThat((List)overwritten).hasSize(2);
        Assertions.assertThat((String)this.valueOf(overwritten, "Module")).isEqualTo("3.0");
        Assertions.assertThat((String)this.valueOf(overwritten, "Material")).isEqualTo("EN8");
    }

    @Test
    void bulkUpsertCreatesAndUpdatesByNameWithoutDuplicates() {
        Item item = this.draftItem("Bulk Specification Gear", GearType.SPUR);
        List created = this.specificationService.bulkUpsert(item.getId(), this.bulkRequest(List.of(this.entry("Module", "2.0", "mm"), this.entry("Material", "EN8", null))));
        Assertions.assertThat((List)created).hasSize(2);
        List updated = this.specificationService.bulkUpsert(item.getId(), this.bulkRequest(List.of(this.entry("module", "2.75", "mm"), this.entry("Bore Diameter", "25", "mm"))));
        Assertions.assertThat((List)updated).hasSize(3);
        Assertions.assertThat((String)this.valueOf(updated, "Module")).isEqualTo("2.75");
        Assertions.assertThat((String)this.valueOf(updated, "Material")).isEqualTo("EN8");
        Assertions.assertThat((String)this.valueOf(updated, "Bore Diameter")).isEqualTo("25");
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.specificationService.bulkUpsert(item.getId(), this.bulkRequest(List.of(this.entry("Module", "4.0", "mm"), this.entry("MODULE", "4.5", "mm"))))).isInstanceOf(InvalidItemSpecificationOperationException.class)).hasMessageContaining("Duplicate specification");
    }

    @Test
    void templatesAreValidatedForDuplicatesAndGearTypeMismatch() {
        SpecificationTemplateResponseDTO template = this.createSpurTemplate();
        Assertions.assertThatThrownBy(() -> this.templateService.createTemplate(SpecificationTemplateRequestDTO.builder().gearType(GearType.SPUR).templateName(template.getTemplateName().toUpperCase()).build())).isInstanceOf(DuplicateSpecificationTemplateException.class);
        Item helicalItem = this.draftItem("Helical Gear", GearType.HELICAL);
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.specificationService.applyTemplate(helicalItem.getId(), ApplySpecificationTemplateRequestDTO.builder().templateId(template.getId()).values(Map.of("Module", "2.0")).build())).isInstanceOf(InvalidItemSpecificationOperationException.class)).hasMessageContaining("Template is for SPUR");
    }

    private Item draftItem(String name, GearType gearType) {
        Job draft = this.createDraftJob(this.createCustomer(name + " Customer"));
        return this.createItem(draft, name, gearType, 1, "100.00");
    }

    private SpecificationTemplateResponseDTO createSpurTemplate() {
        return this.templateService.createTemplate(SpecificationTemplateRequestDTO.builder().gearType(GearType.SPUR).templateName("Integration Spur Template " + String.valueOf(UUID.randomUUID())).description("Created by integration test").fields(List.of(this.field("Module", "Module", "mm"), this.field("Material", "Material", null))).build());
    }

    private SpecificationTemplateFieldRequestDTO field(String name, String label, String unit) {
        return SpecificationTemplateFieldRequestDTO.builder().parameterName(name).displayLabel(label).unit(unit).inputType(TemplateFieldInputType.TEXT).required(Boolean.valueOf(false)).displayOrder(Integer.valueOf(10)).build();
    }

    private BulkSpecificationRequestDTO bulkRequest(List<BulkSpecificationEntryDTO> entries) {
        return BulkSpecificationRequestDTO.builder().specifications(entries).build();
    }

    private BulkSpecificationEntryDTO entry(String name, String value, String unit) {
        return BulkSpecificationEntryDTO.builder().parameterName(name).parameterValue(value).unit(unit).displayOrder(Integer.valueOf(10)).build();
    }

    private String valueOf(List<ItemSpecificationResponseDTO> specifications, String name) {
        return specifications.stream().filter(specification -> specification.getParameterName().equalsIgnoreCase(name)).map(ItemSpecificationResponseDTO::getParameterValue).findFirst().orElseThrow();
    }
}

