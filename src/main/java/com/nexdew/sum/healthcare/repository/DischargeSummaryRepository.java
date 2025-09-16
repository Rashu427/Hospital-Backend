package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.DischargeSummary;

import java.util.Optional;
import java.util.UUID;

public interface DischargeSummaryRepository  extends  BaseRepository<DischargeSummary , UUID>{

    Optional<DischargeSummary> findByIpdDetailsId(String ipdDetailsId);
}
