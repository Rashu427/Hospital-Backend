package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.service.impl.AssetsServiceImpl;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.codec.binary.Base64;

import java.time.LocalDateTime;
import java.util.List;
@RestController
@RequestMapping("/assets/")
@RequiredArgsConstructor
@Slf4j
public class AssetsController {

	private final AssetsServiceImpl assetService;


	@PostMapping(value = "create")
	public ResponseEntity<ApiResponse> createAssets(@RequestParam("file") MultipartFile[] files) {
		log.info("create a new asset" + LocalDateTime.now());
		List<String> assetIdList = this.assetService.addAssets(files);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "File added successfully", assetIdList),
				HttpStatus.CREATED);
	}

	@PostMapping(value = "create/base64")
	public ResponseEntity<ApiResponse> base64ConvertToFile(@RequestParam("imageValue") String imageValue){
		 List<String> assetIdList = this.assetService.fileUploadInBase64(imageValue);
		 return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "File added successfully", assetIdList),
				 HttpStatus.CREATED);
	 }

	@GetMapping(value="/get/{assetId}")
	public ResponseEntity<Resource> getAllAssets(@PathVariable String assetId) {
		Resource resource = assetService.getS3ImageByAssetId(assetId);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(MediaType.IMAGE_PNG_VALUE))
				.body(resource);
	}
}
