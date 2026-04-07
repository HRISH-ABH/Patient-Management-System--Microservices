package com.patientsys.patientservice.service;

import com.patientsys.patientservice.dto.CreatePatientDTO;
import com.patientsys.patientservice.dto.PatientRequestDTO;
import com.patientsys.patientservice.dto.PatientResponseDTO;
import com.patientsys.patientservice.exception.EmailAlreadyExists;
import com.patientsys.patientservice.exception.PatientNotFound;
import com.patientsys.patientservice.helper.PatientMapper;
import com.patientsys.patientservice.model.Patient;
import com.patientsys.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<PatientResponseDTO> getPatients() {
        List<Patient> patientsList = patientRepository.findAll();
        return patientsList.stream().map(PatientMapper::mapToPatientResponseDTO).toList();
    }

    public PatientResponseDTO createPatient(CreatePatientDTO patientRequestDTO) {

        if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new EmailAlreadyExists(patientRequestDTO.getEmail());
        }
        Patient patient = patientRepository.save(PatientMapper.mapToPatientCreate(patientRequestDTO));
        return PatientMapper.mapToPatientResponseDTO(patient);
    }

    public PatientResponseDTO getPatient(UUID id) {
        return PatientMapper.mapToPatientResponseDTO(patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFound("Couldn't find the patient with ID :" + id)));
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFound("Couldn't find the patient with ID :" + id));


        if (patientRequestDTO.getName() != null) {
            patient.setName(patientRequestDTO.getName());

        }
        if (patientRequestDTO.getEmail() != null && !patientRequestDTO.getEmail().equals(patient.getEmail())) {
            patient.setEmail(patientRequestDTO.getEmail());
        }
        if (patientRequestDTO.getAddress() != null) {
            patient.setAddress(patientRequestDTO.getAddress());
        }

        if (patientRequestDTO.getDateOfBirth() != null) {
            patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        }
        //patient.setRegisteredDate(LocalDate.parse(patient.getRegisteredDate()));

        return PatientMapper.mapToPatientResponseDTO(patientRepository.save(patient));

    }

    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
}
