package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.ModuleType;
import com.nexdew.sum.healthcare.entity.Module;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModuleRepository extends PagingAndSortingRepository<Module,String> {

	List<Module> findAllByTypeAndStatus(ModuleType type, boolean status);

	List<Module> findAllByTypeInAndStatus(List<ModuleType> type, boolean status);

	List<Module> findAllByModuleIdIn(List<String> id);

}
