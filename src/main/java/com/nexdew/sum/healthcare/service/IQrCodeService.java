package com.nexdew.sum.healthcare.service;

public interface IQrCodeService {
    String generateQRCodeBase64(String qrCodeContent, int width, int height);
}
