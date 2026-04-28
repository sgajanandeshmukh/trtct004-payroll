package com.trtct004.hrpayroll.payrollprocessing.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter: maps EmployeeType enum to/from single-char legacy DB codes.
 * DB stores 'F' (FULL_TIME), 'P' (PART_TIME), 'C' (CONTRACTOR) — HV-039, HV-040, HV-050.
 */
@Converter(autoApply = false)
public class EmployeeTypeConverter implements AttributeConverter<EmployeeType, String> {

    @Override
    public String convertToDatabaseColumn(EmployeeType attribute) {
        return attribute == null ? null : attribute.getLegacyCode();
    }

    @Override
    public EmployeeType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : EmployeeType.fromLegacyCode(dbData);
    }
}
