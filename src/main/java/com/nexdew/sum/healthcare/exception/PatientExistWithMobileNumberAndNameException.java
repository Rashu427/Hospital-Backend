package com.nexdew.sum.healthcare.exception;

import com.nexdew.sum.healthcare.constants.Message;

public class PatientExistWithMobileNumberAndNameException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PatientExistWithMobileNumberAndNameException()
    {
        super(Message.PATIENT_EXIST);
    }
}
