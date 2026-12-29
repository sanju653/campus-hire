package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.entity.Batch;
import com.smartplacement.smartplacement.entity.College;
import com.smartplacement.smartplacement.entity.Department;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.repository.BatchRepository;
import com.smartplacement.smartplacement.repository.CollegeRepository;
import com.smartplacement.smartplacement.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterDataService {

    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;

    public List<College> getAllColleges() {
        return collegeRepository.findAll();
    }

    @Transactional
    public College addCollege(String name, String code) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("College name is required");
        }
        if (collegeRepository.existsByNameIgnoreCase(name.trim())) {
            throw new BadRequestException("College already exists: " + name);
        }
        return collegeRepository.save(College.builder()
                .name(name.trim())
                .code(code != null ? code.trim().toUpperCase() : null)
                .build());
    }

    @Transactional
    public void deleteCollege(Long id) {
        collegeRepository.deleteById(id);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department addDepartment(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Department name is required");
        }
        if (departmentRepository.existsByNameIgnoreCase(name.trim())) {
            throw new BadRequestException("Department already exists: " + name);
        }
        return departmentRepository.save(Department.builder().name(name.trim().toUpperCase()).build());
    }

    @Transactional
    public void deleteDepartment(Long id) {
        departmentRepository.deleteById(id);
    }

    public List<Batch> getAllBatches() {
        return batchRepository.findAllByOrderByGraduationYearAsc();
    }

    @Transactional
    public Batch addBatch(Integer year) {
        if (year == null || year < 2020 || year > 2040) {
            throw new BadRequestException("Valid graduation year (2020-2040) is required");
        }
        if (batchRepository.existsByGraduationYear(year)) {
            throw new BadRequestException("Batch already exists: " + year);
        }
        return batchRepository.save(Batch.builder().graduationYear(year).build());
    }

    @Transactional
    public void deleteBatch(Long id) {
        batchRepository.deleteById(id);
    }
}
