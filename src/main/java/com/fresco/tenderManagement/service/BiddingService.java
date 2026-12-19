package com.fresco.tenderManagement.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.fresco.tenderManagement.model.BiddingModel;
import com.fresco.tenderManagement.model.UserModel;
import com.fresco.tenderManagement.repository.BiddingRepository;
import com.fresco.tenderManagement.repository.UserRepository;

@Service
public class BiddingService {

    @Autowired
    UserRepository urepo;

    @Autowired
    private BiddingRepository biddingRepository;

    @Autowired
    private UserService userService;

    public ResponseEntity<Object> postBidding(BiddingModel biddingModel) {
        try {
            String userEmail = getUserEmail();
            UserModel userModel = urepo.findByEmail(userEmail);

            if("BIDDER".equals(userModel.getRole().getRolename())){
                biddingModel.setBidderId(userModel.getId());
                biddingModel.setDateOfBidding(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

                biddingRepository.save(biddingModel);
            }
            return ResponseEntity.status(201).body(biddingModel);
        } catch (Exception e){
            return ResponseEntity.status(400).body("Bad Request");
        }
    }

    public ResponseEntity<Object> getBidding(double bidAmount) {
        try {
            List<BiddingModel> biddingModels = biddingRepository.findByBidAmountGreaterThan(bidAmount);
            if(biddingModels.isEmpty()){
                return ResponseEntity.status(400).body("no data available");
            }
            return ResponseEntity.ok(biddingModels);
        } catch (Exception e){
            return ResponseEntity.status(400).body("Bad Request");
        }
    }

    public ResponseEntity<Object> updateBidding(int id, BiddingModel model) {
        try {
            BiddingModel existingModel = biddingRepository.findById(id).orElse(null);

            if(existingModel == null){
                return ResponseEntity.status(400).body("Bad Request");
            }

            existingModel.setStatus(model.getStatus());

            return ResponseEntity.ok(biddingRepository.save(existingModel));

        } catch (Exception e){
            return ResponseEntity.status(400).body("Bad Request");
        }
    }

    public ResponseEntity<Object> deleteBidding(int id) {
        try {
            String userEmail = getUserEmail();
            UserModel userModel = urepo.findByEmail(userEmail);

            BiddingModel existModel = biddingRepository.findById(id).orElse(null);

            if(existModel == null){
                return ResponseEntity.status(400).body("not found");
            }

            if(userModel.getRole().getRolename().equals("APPROVER") || (userModel.getRole().getRolename().equals("BIDDER") && userModel.getId() == existModel.getBidderId())){
                biddingRepository.deleteById(id);
                return ResponseEntity.status(204).body("deleted Successfully");
            }

            return ResponseEntity.status(403).body("you don’t have permission");
        } catch (Exception e){
            return ResponseEntity.status(400).body("Bad Request");
        }
    }

    private String getUserEmail(){
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(principal instanceof UserDetails){
            return ((UserDetails) principal).getUsername();
        } else {
            return null;
        }
    }

}
