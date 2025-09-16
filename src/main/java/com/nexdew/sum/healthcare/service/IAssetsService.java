package com.nexdew.sum.healthcare.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import org.springframework.core.io.Resource;
public interface IAssetsService {

	List<String> addAssets(MultipartFile[] file);
	Resource getS3ImageByAssetId(String assetId);


}
