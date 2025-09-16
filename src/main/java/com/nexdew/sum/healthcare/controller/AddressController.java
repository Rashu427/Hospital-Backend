package com.nexdew.sum.healthcare.controller;


import com.nexdew.sum.healthcare.constants.HealthCareErrorResponse;
import com.nexdew.sum.healthcare.entity.City;
import com.nexdew.sum.healthcare.entity.Country;
import com.nexdew.sum.healthcare.entity.State;
import com.nexdew.sum.healthcare.service.IAddressService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/address")
public class AddressController {



   private final IAddressService addressService;

    @GetMapping(value = "/countries")
    public ResponseEntity<ApiResponse>  getAllCountries(){
        List<Country> countries =  addressService.getALlCountries();

        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"countries by zipcode",countries),
                HttpStatus.OK);

    }

    @GetMapping(value = "/states/{countryId}")
    public ResponseEntity<ApiResponse> getAllStatesByCountry(@PathVariable boolean status){
        List<State> states = addressService.findStateList(true);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"list of all states " ,states),
                HttpStatus.OK);
    }

    @GetMapping(value = "/states")
    public ResponseEntity<ApiResponse> getAllStatesByStatus(){
        List<State> states = addressService.findStateList(true);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"list of all states " ,states),
                HttpStatus.OK);
    }
    @GetMapping(value = "/cities")
    public ResponseEntity<ApiResponse> getAllCites(){
        List<City> cities =  addressService.getCitiesList(true);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"list of cities : ", cities),
                HttpStatus.OK);
    }

    @GetMapping(value = "/cities/{stateId}")
    public ResponseEntity<ApiResponse> getAllCitesOfState(@PathVariable long stateId){
        List<City> cities =  addressService.getCitiesOfAState(stateId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"list of cities of state : " + stateId ,cities),
                HttpStatus.OK);
    }



    @GetMapping(value = "/city/zip/{zipcode}")
    public  ResponseEntity<ApiResponse> getCityByZipcode(@PathVariable String zipcode){
        Optional<City> cityByZip = addressService.getCityByZipCode(zipcode);
        if(!cityByZip.isEmpty()) {
            return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"city by zipcode",cityByZip.get()),
                    HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>(new ApiResponse(HttpStatus.NOT_FOUND,"Invalid Zipcode", HealthCareErrorResponse.NO_CITY_FOUND_FOR_GIVEN_ZIPCODE),
                    HttpStatus.NOT_FOUND);

        }

    }
}
