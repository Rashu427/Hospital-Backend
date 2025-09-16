package com.nexdew.sum.healthcare.service;



import com.nexdew.sum.healthcare.entity.City;
import com.nexdew.sum.healthcare.entity.Country;
import com.nexdew.sum.healthcare.entity.State;
import com.nexdew.sum.healthcare.entity.UserProfile;
import com.nexdew.sum.healthcare.model.request.CreateAddressRequest;

import java.util.List;
import java.util.Optional;

public interface IAddressService {

    public List<State> getAllStatesByCountry(String countrydId);
    public  List<State> findStateList(boolean status);
    public  List<City>  getCitiesList(boolean status);

    public  List<City>  getCitiesOfAState(long stateId);


    public Optional<City> getCityByZipCode(String zipcode);

    public  List<Country> getALlCountries();

    public void saveOrUpdateAddress(CreateAddressRequest createAddressRequest, UserProfile userProfile);


}