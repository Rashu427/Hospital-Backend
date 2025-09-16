package com.nexdew.sum.healthcare.aws;


import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.costandusagereport.model.AWSRegion;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;


@Service
@Slf4j
public class AmazonS3Client {

    @Value("${cloud.aws.credentials.access-key}")
    private String accessKey;

    @Value("${cloud.aws.credentials.secret-key}")
    private String secretKey;

    @Value("${cloud.aws.s3.bucket.name}")
    private String bucketName;

    @Value("${com.aws.s3.endPointUrl}")
    private String endpointUrl;

    private AmazonS3 s3Client;


   @PostConstruct
   public void init(){
       AWSCredentials credentials = new BasicAWSCredentials(this.accessKey, this.secretKey);
       s3Client = AmazonS3ClientBuilder.standard()
               .withCredentials(new AWSStaticCredentialsProvider(credentials))
               .withRegion(AWSRegion.UsEast1.toString()).build();
   }
    public String uploadFile(InputStream inputStream, String fileName) {
        String fileUrl = "";
        try {
            fileUrl = endpointUrl + "/" + bucketName + "/" + fileName;
            uploadFileTos3bucket(fileName,inputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return fileUrl;
    }

    public String generateFileName(MultipartFile multiPart) {
         if(multiPart.getOriginalFilename()==null) {
             throw new ResourceNotFoundExeception("file is not found");
         }
         return new Date().getTime()+multiPart.getOriginalFilename().replace(" ", "_");

    }

    private void uploadFileTos3bucket(String fileName, InputStream stream) throws IOException {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(stream.available());
        s3Client.putObject(new PutObjectRequest(bucketName, fileName, stream,metadata));
    }

    public Resource getS3ObjectAsResource(String fileName)  {
        if(!s3Client.doesBucketExistV2(bucketName)) {
            throw new ResourceNotFoundExeception("Bucket Not found");
        }
        S3Object s3object = s3Client.getObject(bucketName, fileName);
        S3ObjectInputStream inputStream = s3object.getObjectContent();
        return new InputStreamResource(inputStream);
    }


}


