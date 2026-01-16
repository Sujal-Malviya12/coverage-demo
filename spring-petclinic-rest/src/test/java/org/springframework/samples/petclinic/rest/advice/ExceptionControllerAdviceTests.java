package org.springframework.samples.petclinic.rest.advice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.rest.controller.PetRestController;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.DataIntegrityViolationException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests ExceptionControllerAdvice via controller endpoints
 */
@WebMvcTest(PetRestController.class)
class ExceptionControllerAdviceTests {

    @Autowired
    private MockMvc mockMvc;

    // REQUIRED mocks for controller constructor
    @MockBean
    private ClinicService clinicService;

    @MockBean
    private PetMapper petMapper;

    // ---------- 404 NOT FOUND ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void shouldReturn404WhenPetNotFound() throws Exception {
        when(clinicService.findPetById(999)).thenReturn(null);

        mockMvc.perform(get("/api/pets/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void shouldReturn404ForDataIntegrityViolation() throws Exception {
        when(clinicService.findPetById(999)).thenThrow(new DataIntegrityViolationException("boom"));

        mockMvc.perform(get("/api/pets/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // ---------- 400 BAD REQUEST ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void shouldReturn400ForInvalidPathVariable() throws Exception {
        mockMvc.perform(get("/api/pets/abc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void shouldReturn500ForUnhandledException() throws Exception {
        when(clinicService.findPetById(999)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/pets/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }
}

