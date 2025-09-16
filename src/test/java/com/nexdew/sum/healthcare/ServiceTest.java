package com.nexdew.sum.healthcare;

import com.nexdew.sum.healthcare.entity.Country;
import com.nexdew.sum.healthcare.entity.UserProfile;
import com.nexdew.sum.healthcare.model.request.CreateAddressRequest;

import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.repository.CityRepository;
import com.nexdew.sum.healthcare.repository.CountryRepository;
import com.nexdew.sum.healthcare.repository.StateRepository;
import com.nexdew.sum.healthcare.service.impl.AddressService;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.not;
import static org.assertj.core.internal.bytebuddy.matcher.ElementMatchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
public class ServiceTest {

    @InjectMocks
    private AddressService addressService;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private StateRepository stateRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private CreateAddressRequest createAddressRequest;

    @Mock
    private UserProfile userProfile;

    private List<Country> countries;

    @BeforeEach
    public void init(){
        Country country = new Country();
        country.setName("india");
        country.setName("usa");
        countries = List.of(country);

        createAddressRequest = new CreateAddressRequest();
        createAddressRequest.setAddressLine("11");
        createAddressRequest.setCountry("11");
        createAddressRequest.setCity("11");
        createAddressRequest.setState("11");
    }


    @Test
    @DisplayName("get all countries in service")
    public void getCountries(){
        when(countryRepository.findAll()).thenReturn(countries);
        List<Country> countries1 = addressService.getALlCountries();
        assertEquals(countries1,countries);
    }

    @Test
    @DisplayName("save address")
//    @RepeatedTest(1)
    public void saveAddress(){
//        System.out.println("Running test -> " + repetitionInfo.getCurrentRepetition());

        when(!countryRepository.existsById(1l)).thenThrow(ResourceNotFoundExeception.class);
        assertThrows(ResourceNotFoundExeception.class,()-> addressService.saveOrUpdateAddress(createAddressRequest,userProfile));

//        assertTrue(createAddressRequest.getAddressLine() == null);
    }


}
