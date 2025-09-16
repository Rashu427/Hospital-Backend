package com.nexdew.sum.healthcare.model.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordRequest {
 
  @NotNull(message="Current password field is  not null")
  @NotBlank
  private String currentPassword;
  @NotNull(message="New password field is not null")
  @NotBlank
  private String newPassword;
  @NotBlank
  @NotNull(message="Confirm password field is not null")
  private String confirmPassword;
}
