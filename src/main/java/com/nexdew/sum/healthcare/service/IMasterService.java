package com.nexdew.sum.healthcare.service;


import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.MedicineMaster;
import com.nexdew.sum.healthcare.entity.Module;

import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.MedicineResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public interface IMasterService {


	    public List<Module> getAllModules();

		String createMasterData(MasterRequest masterRequest);
		String createModule(MasterRequest masterRequest);

		String createFeature(MasterRequest masterRequest);

		String createPermission(MasterRequest masterRequest);


	    public List<Features> getFeatureByModule(String moduleId);
	    
	    public Page<ControlUnit> getAllControlUnits(FilterRequest baseRequest);
	    
	    public ControlUnit getControlUnitsById(String id);
	    
	    public String addControlUnit(CreateControlUnitRequest createControlUnitRequest);
	    public void addMedicineMaster(MedicineMasterRequest medMasterRequest);
	    public void updateMedicineMaster(MedicineMasterRequest medMasterRequest);
		public String deleteMedicineMaster(UUID medicineId);
		public MedicineResponse getMedicineMasterById(UUID medicineId);

		Map<String, List<Features>> getFeaturesGroupByModules();

		List<ControlUnit> getControlListByType(String type, String hospitalId);

		List<ControlUnit> getAllControlUnits(String hospitalId);
		List<MedicineMaster> getAllMedicineList(String hospitalId);

    	void deleteControlUnit(String controlUnitId);

		void updateControlUnit(ControlUnitRequestDTO controlUnit);

    	void saveFromCSV(MultipartFile file, String hospitalId);
		void saveFromCSVService(MultipartFile file, String hospitalId,String organisationId);
		Page<MedicineResponse> getListOfMedicines(MedicineSearchRequest filterRequest) ;
}
