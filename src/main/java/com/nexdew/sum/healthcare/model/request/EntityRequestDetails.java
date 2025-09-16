package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntityRequestDetails extends FilterRequest{
  private String entityType;
  private String entityName;
  private String entityId;
	
}
