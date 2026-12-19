package com.fresco.tenderManagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fresco.tenderManagement.model.BiddingModel;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingRepository extends JpaRepository<BiddingModel, Integer> {

    List<BiddingModel> findByBidAmountGreaterThan(double bidAmount);
}
