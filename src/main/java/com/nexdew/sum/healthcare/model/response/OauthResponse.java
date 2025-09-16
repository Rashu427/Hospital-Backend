package com.nexdew.sum.healthcare.model.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OauthResponse {

   private String accessToken;

   private String tokenType;

   private String refreshToken;

    private Double expiresIn;

  private String scope;

}
