package com.smartplacement.smartplacement.security;

import com.smartplacement.smartplacement.entity.Batch;
import com.smartplacement.smartplacement.entity.College;
import com.smartplacement.smartplacement.entity.Department;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.repository.BatchRepository;
import com.smartplacement.smartplacement.repository.CollegeRepository;
import com.smartplacement.smartplacement.repository.DepartmentRepository;
import com.smartplacement.smartplacement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;

    @Value("${app.admin.email:admin@smartplacement.edu}")
    private String defaultAdminEmail;

    @Value("${app.admin.password:Admin@123}")
    private String defaultAdminPassword;

    @Override
    public void run(String... args) {
        boolean hasAdmin = userRepository.findAll().stream()
                .anyMatch(u -> "ADMIN".equalsIgnoreCase(u.getRole()) || "TPO_ADMIN".equalsIgnoreCase(u.getRole()));

        if (!hasAdmin && !userRepository.existsByEmail(defaultAdminEmail.toLowerCase().trim())) {
            User admin = User.builder()
                    .firstName("Campus")
                    .lastName("Admin")
                    .email(defaultAdminEmail.toLowerCase().trim())
                    .password(passwordEncoder.encode(defaultAdminPassword))
                    .role("TPO_ADMIN")
                    .emailVerified(true)
                    .accountStatus("ACTIVE")
                    .build();

            userRepository.save(admin);
            log.info("Seeded default TPO_ADMIN account: {}", defaultAdminEmail);
        }

        // Seed default College, Departments, and Batches if empty
        if (collegeRepository.count() == 0) {
            collegeRepository.save(College.builder().name("SmartPlacement Institute of Technology").code("SPIT").build());
        }
        if (departmentRepository.count() == 0) {
            for (String dept : new String[]{"CSE", "IT", "ECE", "BCA", "MCA"}) {
                departmentRepository.save(Department.builder().name(dept).build());
            }
        }
        if (batchRepository.count() == 0) {
            for (int yr : new int[]{2025, 2026, 2027, 2028}) {
                batchRepository.save(Batch.builder().graduationYear(yr).build());
            }
        }
    }
}
