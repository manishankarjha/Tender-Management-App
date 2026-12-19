package com.fresco.tenderManagement.configuration;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.fresco.tenderManagement.model.RoleModel;
import com.fresco.tenderManagement.model.UserModel;
import com.fresco.tenderManagement.repository.RoleRepository;
import com.fresco.tenderManagement.repository.UserRepository;

//@Component
//public class DataLoader implements ApplicationRunner {
//
//
//    @Autowired
//    private RoleRepository roleRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    public void run(ApplicationArguments args) throws InterruptedException {
//
//        roleRepository.save(new RoleModel("BIDDER"));
//        roleRepository.save(new RoleModel("APPROVER"));
//
//        userRepository.save(new UserModel(1,"bidder1","companyOne","bidder123$","bidderemail@gmail.com", new RoleModel(1)));
//        userRepository.save(new UserModel(2,"bidder2","companyTwo","bidder789$","bidderemail2@gmail.com",new RoleModel(1)));
//        userRepository.save(new UserModel(3,"approver","defaultCompany","approver123$", "approveremail@gmail.com",new RoleModel(2)));
//    }
//
//}

@Component
public class DataLoader implements ApplicationRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // Insert roles only if not exists
        RoleModel bidderRole = roleRepository.findByRolename("BIDDER")
                .orElseGet(() -> roleRepository.save(new RoleModel("BIDDER")));

        RoleModel approverRole = roleRepository.findByRolename("APPROVER")
                .orElseGet(() -> roleRepository.save(new RoleModel("APPROVER")));

        // Insert users only if not exists (email is unique)
        if (!userRepository.existsByEmail("bidderemail@gmail.com")) {
            userRepository.save(new UserModel(
                    "bidder1",
                    passwordEncoder.encode("bidder123$"),
                    "bidderemail@gmail.com",
                    bidderRole
            ));
        }

        if (!userRepository.existsByEmail("bidderemail2@gmail.com")) {
            userRepository.save(new UserModel(
                    "bidder2",
                    passwordEncoder.encode("bidder789$"),
                    "bidderemail2@gmail.com",
                    bidderRole
            ));
        }

        if (!userRepository.existsByEmail("approveremail@gmail.com")) {
            userRepository.save(new UserModel(
                    "approver",
                    passwordEncoder.encode("approver123$"),
                    "approveremail@gmail.com",
                    approverRole
            ));
        }
    }
}
