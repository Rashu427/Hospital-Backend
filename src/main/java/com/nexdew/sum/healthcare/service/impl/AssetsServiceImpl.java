package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.aws.AmazonS3Client;
import com.nexdew.sum.healthcare.entity.Assets;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.repository.AssetsRepository;
import com.nexdew.sum.healthcare.service.IAssetsService;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssetsServiceImpl implements IAssetsService {

	private final AssetsRepository assetsRepository;

	private final DateService dateService;

	private final AmazonS3Client amazonS3Client;

	private static final String ADMIN="admin";

	@Override
	public List<String> addAssets(MultipartFile[] files)  {
		List<String> assetsList = new ArrayList<>();
		for(MultipartFile file:files){
			String fileName = amazonS3Client.generateFileName(file);
			String uniqueId = HealthCareUtils.createUniqueId(fileName + new Date() + UUID.randomUUID());
			try {
				InputStream inputStream = file.getInputStream();
				String path = amazonS3Client.uploadFile(inputStream,fileName);
				Assets assets = Assets.builder().assetsId(uniqueId).name(fileName).url(path).status(true)
						.createdAt(dateService.getCurrentDateTime()).updatedAt(dateService.getCurrentDateTime())
						.createdBy(ADMIN).updatedBy(ADMIN).build();
				assetsRepository.save(assets);
				assetsList.add(uniqueId);
			} catch (Exception e) {
				log.error("Error storing the image");
			}
		}
		return assetsList;

	}

	public List<String> fileUploadInBase64(String imageValue){
		List<String> assetsList = new ArrayList<>();
		byte[] imageByte = Base64.decodeBase64(imageValue);
		InputStream file = new ByteArrayInputStream(imageByte);
		String fileName = "Base64 :"+  new Date().getTime();
		String path = amazonS3Client.uploadFile(file,fileName);
		String uniqueId = HealthCareUtils.createUniqueId(fileName + new Date() + UUID.randomUUID());
		Assets assets = Assets.builder().assetsId(uniqueId).name(fileName).url(path).status(true)
				.createdAt(dateService.getCurrentDateTime()).updatedAt(dateService.getCurrentDateTime())
				.createdBy(ADMIN).updatedBy(ADMIN).build();
		assetsRepository.save(assets);
		assetsList.add(uniqueId);
		return assetsList;
	}


	@Override
	public Resource getS3ImageByAssetId(String assetId)  {
			Optional<Assets> asset = assetsRepository.findById(assetId);
			if(asset.isPresent()) {
				String fileName = asset.get().getName();
				if(StringUtils.isNotBlank(fileName)){
					return amazonS3Client.getS3ObjectAsResource(fileName);
				}
			}
			throw new ResourceNotFoundExeception("Asset not found for id"+assetId);
	}
}

