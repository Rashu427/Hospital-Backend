package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.BedStatus;
import com.nexdew.sum.healthcare.entity.Bed;
import com.nexdew.sum.healthcare.model.response.BedResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BedRepository extends BaseRepository<Bed, String> {
    List<BedResponse> findBedByRoomIdAndStatusTrue(String roomId);

    Optional<Bed> findRoomIdById(String bedId);

    boolean existsByRoomIdAndBedNumber(String uniqueRoomId, String bedId);

    @Modifying
    @Query("update Bed b set b.status = false where b.id = :bedId")
    void deleteBedByBedId(@Param("bedId") String bedId);

    boolean existsByIdAndBedStatus(String bedId, BedStatus bedStatus);

    @Modifying
    @Query("update Bed b set b.bedStatus = :bedStatus  where b.id = :id")
    void updateBedStatus(@Param(value = "bedStatus") BedStatus bedStatus, @Param(value = "id") String id);
}
