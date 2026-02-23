package com.lunar.rocket.common.persistence;

import com.lunar.rocket.common.persistence.entity.RocketEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RocketRepository extends JpaRepository<RocketEvent, String> {

    List<RocketEvent> findByChannelAndProcessedOrderByMessageNumberAsc(UUID channel, boolean processed);

}
