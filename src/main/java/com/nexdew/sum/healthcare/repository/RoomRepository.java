package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Room;
import com.nexdew.sum.healthcare.model.response.RoomResponse;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends BaseRepository<Room, String> {


    boolean existsByWardIdAndRoomNumber(String wardId, String roomNumber);
    boolean existsByWardIdAndId(String wardId, String roomNumber);

    List<RoomResponse> findRoomByWardIdAndStatusTrue(String wardId);


    Optional<Room> findWardIdAndChargesById(String roomId);

    @Modifying
    @Query("update Room r set r.status = false where r.id = :roomId")
    void deleteRoomByRoomId(@Param("roomId") String roomId);
}
