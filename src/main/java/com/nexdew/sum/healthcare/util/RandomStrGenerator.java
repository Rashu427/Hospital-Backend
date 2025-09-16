package com.nexdew.sum.healthcare.util;

import org.apache.commons.lang3.RandomStringUtils;

public class RandomStrGenerator {

	public String getAlphaNumericString() {

		return  RandomStringUtils.random(8, "qwert1234!@#");
	}
}
