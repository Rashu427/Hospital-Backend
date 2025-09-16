package com.nexdew.sum.healthcare.constants;



public class Message {

	private Message()
	{

	}
	public static final String MESSAGE_INVALID_DATA = "Invalid data.";
	public static final String OPD_EXISTS = "Opd Already Exists";
	public static final String UHID_EXISTS = "Uhid Already Exists";
	public static final String MOBILE_NUMBER_NOT_EXIST="Mobile number not exist";

	public static final String INVALID_DOCTOR_FEES = "Invalid Doctor Fees";
	public static final String NO_DISCOUNT_AUTHORITY_AVAILABLE = "No Discount Authority Available";
	public static final String INVALID_EXPENSE_DETAIL = "Invalid Expense Details";

	public static final String PATIENT_DOES_EXIST_FOR_THIS_UHID = "Patient does not exist uhid";
	public static final String INVALID_TPA_ID = "Invalid Tpa Id";
	public static final String INVALID_SERVICE_ID = "Invalid Service Id";

	public   static final String TPA_NOT_EXISTS="TPA Does not exists";
	public  static  final  String INVALID_UHID="Uhid does not exists";
	public static final  String COUNTRY_NOT_EXISTS="Country not exists";
	public static final  String STATE_NOT_EXISTS="State not exists";
	public  static final  String CITY_NOT_EXISTS="City not exists";
	public  static  final  String INVALID_LAB_TEST="Invalid Lab Test Id";

	public   static final String IPD_DOES_NOT_EXIST="Ipd does not exist";
	public   static final String DUPLICATE_NAME_TPA="Duplicate name,already exists";
	public static final String MESSAGE_EXCEPTION_OCCURRED = "Exception occurred while execution";
	public  static  final String BED_HISTORY_UNAVAILABLE="Bed History Does not exists";
	public  static  final  String INVALID_MOBILE="Please Enter a Valid Mobile Number";
	public  static  final  String INVALID_HOSPITAL_ID="Invalid Hospital Id";
	public  static  final  String ORDER_DOES_NOT_EXIST="Order does not exists";
	public  static  final  String INVALID_ORDER_ITEM="Order Item not exists";

	public static final String OCCUPIED = "Bed is occupied or not exists";
	public static final String PATIENT_ALREADY_ADMITTED = "Patient Already Admitted";

	public static final String O = "Bed is occupied or not exists";
	public  static final String INVALID_DOCTOR_VISIT_ID="Invalid Doctor Visit Id Details";
	public  static final String INVALID_MEDICINE="Medicine does not exists";
	public  static final String INVALID_ROOMTRANSFER_DATE="Invalid date must be greater than  or equal to admission date";
	public  static final String INVALID_DISCHARGE_SUMMARY="Invalid Discharge Summary details ";
	public  static final String INVALID_DETAILS="Invalid Details for Report Preferences ";
	public  static final String DISCHARGE_SUMMARY_ALREADY_EXISTS="Discharge Summary for this Ipd ,already exists";


	public static final String MOBILE_NUMBER_EXIST = "This mobile number is already exist.";
	public static final String USER_NOT_EXIST = "User does not exist.";
	public static final String ROOM_ALREADY_EXIST = "Room Already exist.";

	public static final String BED_DOES_NOT_EXIST = "Bed does Not exist";

	public static final String BED_ALREADY_EXIST = "Bed already exist.";
	public static final String DOCTOR_EXIST = "User already exist with this mobile number.";
	public static final String NO_ORGANISATION_EXIST = "Organisation does not exist.";
	public static final String NO_HOSPITAL_EXIST = "Hospital does not exist.";
	public static final String INVALID_ID = "This ID is invalid.";
	public static final String INVALID_PATIENT_ID = "This patient is invalid.";
	public static final String SIGN_UP_SUCCESS = "User created successfully.";

	public static final String USER_PATIENT = "User seems to be a Patient.";

	public static final String PATIENT_NOT_EXIST = "Patient does not exist.";
	public static final String PATIENT_EXIST = "Patient exists with same name and mobile number.";
	public static final String DOCTOR_NOT_EXIST = "Doctor does not exist.";

	public static final String AGENT_NOT_EXIST = "Agent does not exist.";

	public static final String CATEGORY_NOT_EXIST = "Category does not exist.";

	public static final String WARD_NOT_EXIST = "Ward does not exist.";

    public static final String APPOINTMENT_NUMBER_ALREADY_EXISTS = "Appointment number already exist for today";
	public static final String APPOINTMENT_ALREADY_BOOKED_PATIENT = "Appointment already booked with this mobile number and given doctor";
	public static final String APPOINTMENT_ALREADY_BOOKED_SLOT = "Appointment already booked for this slot and given doctor";

	public static final String DOCTOR_SLOT_NOT_EXIST = "Doctor slot does not exist";
	public static final String APPOINTMENT_NOT_EXISTS = "Appointment does not exist for given mobile number";
    public static final String ROOM_NOT_EXISTS = "Room does not exist";
	public static final String BED_NOT_EXISTS = "Bed does not exist";
	public static final String INVALID_IPD_DETAILS = "Ipd Details are Invalid";

	public static final String BED_NOT_ALLOTED = "Bed does not alloted to patient";
    public static final String IPD_NUMBER_ALREADY_EXISTS = "IPD number already exists";

	public  static  final  String UNAUTHORIZED_ACCESS="Invalid Login,Not Authorized";
	public  static  final  String INVALID_PACKAGE="Invalid Package";
	public  static  final String INVALID_OPD="Opd does not exist";
	public  static  final  String INVALID_CONTROLUNIT="Invalid Control Unit";
	public  static  final  String IPD_INACTIVE="Ipd Id is not in Active State";
	public  static  final  String INVALID_CHARGES="Nagative Values not allowed";
	public  static  final String INVALID_DISCOUNT_AUTHORITY="Invalid Discount Authority";
}
