package com.nexdew.sum.healthcare.constants;

public enum ControlUnitEnum {

	DEPARTMENT(1, "DEPARTMENT"),
	DESIGNATION(2, "DESIGNATION"),
    CATEGORY(3, "CATEGORY"),
	OPD_TYPE(4, "OPD_TYPE"),
	MAIN_GROUP(5, "MAIN_GROUP"),
	PRE_EXISTING_DISEASES(6, "PRE_EXISTING_DISEASES"),
	TEST_METHOD(7, "TEST_METHOD"),
	EXPENSE(8, "EXPENSE"),
	REFERRED_USER(9, "REFERRED_USER"),
	WARD (10,"WARD"),
	AGENT (11,"AGENT"),
	DIAGNOSIS(12,"DIAGNOSIS"),
	PAYMENT_TYPE(13,"PAYMENT_TYPE"),
	RECEIPT_TYPE(14,"RECEIPT_TYPE"),
	RELATION(15,"RELATION"),
	PATIENT_CONDITION(16,"PATIENT_CONDITION"),
	VISIT_TYPE(17,"VISIT_TYPE"),
	REFERRED_TYPE(18,"REFERRED_TYPE"),
	ADMISSION_MODE(19,"ADMISSION_MODE"),
	BILLING_MODE(20,"BILLING_MODE"),
	DOCTOR_DEPARTMENT(21,"DOCTOR_DEPARTMENT"),
	LAB_ITEM_UNIT(22, "LAB_ITEM_UNIT"),
	LAB_ITEM_DEFAULT_VALUE(23, "LAB_ITEM_DEFAULT_VALUE"),
	DOSAGE(24,"DOSAGE"),
	WHEN_(25,"WHEN_"),
	FREQUENCY(26,"FREQUENCY");



	ControlUnitEnum(Integer value, String type){
		this.value = value;
		this.departmentType = type;
	}
	
	private final Integer value;
    private final String departmentType;
    
    public Integer getValue() {
        return this.value;
    }

	public String getdepartmentType()
	{
		return departmentType;
	}
}
