package com.aneeq.travelclinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.aneeq.travelclinic.dto.ClinicRequestDTO;
import com.aneeq.travelclinic.dto.ClinicResponseDTO;
import com.aneeq.travelclinic.entity.Clinic;
import com.aneeq.travelclinic.exception.ResourceNotFoundException;
import com.aneeq.travelclinic.repository.ClinicRepository;

class ClinicServiceTest {

    @Mock
    private ClinicRepository clinicRepository;

    private ClinicService clinicService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        clinicService = new ClinicService(clinicRepository);
    }

    @Test
    void createClinic_shouldReturnSavedClinicResponse() {

        ClinicRequestDTO request = new ClinicRequestDTO();
        request.setName("City Clinic");
        request.setAddress("123 Main Street");
        request.setPhone("091123456");
        request.setEmail("city@clinic.ie");

        Clinic savedClinic = new Clinic(
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getEmail()
        );

        when(clinicRepository.save(any(Clinic.class))).thenReturn(savedClinic);

        ClinicResponseDTO response = clinicService.createClinic(request);

        assertNotNull(response);
        assertEquals("City Clinic", response.getName());
        assertEquals("123 Main Street", response.getAddress());
        assertEquals("091123456", response.getPhone());
        assertEquals("city@clinic.ie", response.getEmail());

        verify(clinicRepository, times(1)).save(any(Clinic.class));
    }

    @Test
    void getClinicById_shouldReturnClinicWhenFound() {

        Long clinicId = 1L;

        Clinic clinic = new Clinic(
                "Westside Clinic",
                "45 Sea Road",
                "091777888",
                "westside@clinic.ie"
        );

        when(clinicRepository.findById(clinicId)).thenReturn(Optional.of(clinic));

        ClinicResponseDTO response = clinicService.getClinicById(clinicId);

        assertNotNull(response);
        assertEquals("Westside Clinic", response.getName());
        assertEquals("45 Sea Road", response.getAddress());
        assertEquals("091777888", response.getPhone());
        assertEquals("westside@clinic.ie", response.getEmail());

        verify(clinicRepository, times(1)).findById(clinicId);
    }

    @Test
    void getClinicById_shouldThrowResourceNotFoundExceptionWhenClinicMissing() {

        Long clinicId = 99L;

        when(clinicRepository.findById(clinicId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> clinicService.getClinicById(clinicId)
        );

        assertEquals("Clinic not found: 99", exception.getMessage());
        verify(clinicRepository, times(1)).findById(clinicId);
    }
    
    
    @Test
    void updateClinic_shouldUpdateExistingClinic() {

        Long clinicId = 1L;

        Clinic existingClinic = new Clinic(
                "Old Clinic",
                "Old Address",
                "091000000",
                "old@clinic.ie"
        );

        ClinicRequestDTO updateRequest = new ClinicRequestDTO();
        updateRequest.setName("Updated Clinic");
        updateRequest.setAddress("New Address");
        updateRequest.setPhone("091999999");
        updateRequest.setEmail("updated@clinic.ie");

        Clinic updatedClinic = new Clinic(
                updateRequest.getName(),
                updateRequest.getAddress(),
                updateRequest.getPhone(),
                updateRequest.getEmail()
        );

        when(clinicRepository.findById(clinicId)).thenReturn(Optional.of(existingClinic));
        when(clinicRepository.save(existingClinic)).thenReturn(updatedClinic);

        ClinicResponseDTO response = clinicService.updateClinic(clinicId, updateRequest);

        assertNotNull(response);
        assertEquals("Updated Clinic", response.getName());
        assertEquals("New Address", response.getAddress());
        assertEquals("091999999", response.getPhone());
        assertEquals("updated@clinic.ie", response.getEmail());

        verify(clinicRepository).findById(clinicId);
        verify(clinicRepository).save(existingClinic);
    }
    
    @Test
    void deleteClinic_shouldDeleteClinicWhenFound() {

        Long clinicId = 1L;

        Clinic clinic = new Clinic(
                "Delete Clinic",
                "Some Address",
                "091222333",
                "delete@clinic.ie"
        );

        when(clinicRepository.findById(clinicId)).thenReturn(Optional.of(clinic));

        clinicService.deleteClinic(clinicId);

        verify(clinicRepository).findById(clinicId);
        verify(clinicRepository).delete(clinic);
    }
}