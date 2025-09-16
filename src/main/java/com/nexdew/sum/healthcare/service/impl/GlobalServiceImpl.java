package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.service.GlobalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GlobalServiceImpl implements GlobalService {

    private static final String CLASSPATH_FOR_ENUM = "com.nexdew.sum.healthcare.constants.";
    @Override
    public Object getAllEnumValues(String enumName){
        List<?> collect = null;
        try{
            Class<?> aClass = Class.forName(CLASSPATH_FOR_ENUM + enumName);
            if(ObjectUtils.isEmpty(aClass.getEnumConstants()))
                throw new ResourceNotFoundExeception("No Enums found");
            collect = Arrays.stream(aClass.getEnumConstants()).collect(Collectors.toList());
        } catch (ClassNotFoundException e){
            throw new ResourceNotFoundExeception(enumName + " Enum not present");
        }
        return collect;
    }
}
