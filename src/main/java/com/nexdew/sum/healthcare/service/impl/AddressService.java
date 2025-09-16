

package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.CreateAddressRequest;
import com.nexdew.sum.healthcare.repository.AddressRepository;
import com.nexdew.sum.healthcare.repository.CityRepository;
import com.nexdew.sum.healthcare.repository.CountryRepository;
import com.nexdew.sum.healthcare.repository.StateRepository;
import com.nexdew.sum.healthcare.service.IAddressService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService implements IAddressService {

  private final  StateRepository stateRepository;

    private final CityRepository cityRepository;

    private final CountryRepository countryRepository;

    private final AddressRepository addressRepository;

    @Override
    public List<State> getAllStatesByCountry(String countryId) {
        return  stateRepository.findByCountryId(countryId);

    }

    @Override
    public List<State> findStateList(boolean status) {
        return stateRepository.findByStatus(status);
    }

    @Override
    public List<City> getCitiesList(boolean status) {
        return cityRepository.findByStatus(status);
    }

    @Override
    public List<City> getCitiesOfAState(long stateId) {
      return  cityRepository.findAllCityOfAState(stateId);

    }

    @Override
    public Optional<City> getCityByZipCode(String zipcode) {
        return cityRepository.findByPincode(zipcode);
    }

    @Override
    public  List<Country>  getALlCountries() {
     return  countryRepository.findAll();
    }

    public void saveOrUpdateAddress(CreateAddressRequest createAddressRequest, UserProfile userProfile) {

        if (
            ObjectUtils.isEmpty(createAddressRequest.getAddressLine()) ||
            ObjectUtils.isEmpty(createAddressRequest.getCountry()) ||
            ObjectUtils.isEmpty(createAddressRequest.getCity()) ||
            ObjectUtils.isEmpty(createAddressRequest.getState())
        ) {
            return;
        }

        if (!countryRepository.existsById(Long.parseLong(createAddressRequest.getCountry()))) {
            throw new ResourceNotFoundExeception("Please provide a valid country");
        }

        if (!stateRepository.existsById(Long.parseLong(createAddressRequest.getState()))) {
            throw new ResourceNotFoundExeception("Please provide a valid state");
        }

        if (!cityRepository.existsById(Long.parseLong(createAddressRequest.getCity()))) {
            throw new ResourceNotFoundExeception("Please provide a valid city");
        }

        Country country = countryRepository.findById(Long.parseLong(createAddressRequest.getCountry())).get();
        State state = stateRepository.findById(Long.parseLong(createAddressRequest.getState())).get();
        City city = cityRepository.findById(Long.parseLong(createAddressRequest.getCity())).get();

        List<Address> addresses = addressRepository.findByUserProfileId(userProfile.getId());

        if(!ObjectUtils.isEmpty(createAddressRequest.getId()) && addresses.size() > 0) {
            addresses = addresses.stream().
                    filter(address -> !address.getId().equals(createAddressRequest.getId()
                    )).collect(Collectors.toList());
        }

        addresses = addresses.stream().map(address -> {
            address.setForemost(Boolean.FALSE);
            return address;
        }).collect(Collectors.toList());

        String uuid = ObjectUtils.isEmpty(createAddressRequest.getId()) ? HealthCareUtils.createUniqueId(userProfile.getId() + new Date() + UUID.randomUUID()) : createAddressRequest.getId();

        Address address  = Address.builder()
                    .id(uuid)
                    .addressLine(createAddressRequest.getAddressLine())
                    .landmark(createAddressRequest.getLandmark())
                    .state(state)
                    .country(country)
                    .city(city)
                    .zipcode(createAddressRequest.getZipcode())
                    .foremost(Boolean.TRUE)
                    .status(true)
                    .userProfile(userProfile)
                    .build();

        addresses.add(address);

        addressRepository.saveAll(addresses);


    }


}
