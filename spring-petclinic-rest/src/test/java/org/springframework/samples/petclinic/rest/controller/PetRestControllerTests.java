package org.springframework.samples.petclinic.rest.controller;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.BDDMockito.given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class PetRestControllerTests {

    @MockitoBean
    private ClinicService clinicService;

    @Autowired
    private PetRestController petRestController;

    @Autowired
    private PetMapper petMapper;

    private MockMvc mockMvc;
    private List<PetDto> pets;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(petRestController)
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build();

        pets = new ArrayList<>();

        PetTypeDto type = new PetTypeDto();
        type.setId(1);
        type.setName("dog");

        PetDto pet1 = new PetDto();
        pet1.setId(1);
        pet1.setName("Rosy");
        pet1.setBirthDate(LocalDate.now());
        pet1.setType(type);

        PetDto pet2 = new PetDto();
        pet2.setId(2);
        pet2.setName("Jewel");
        pet2.setBirthDate(LocalDate.now());
        pet2.setType(type);

        pets.add(pet1);
        pets.add(pet2);
    }

    // ---------- GET PET BY ID ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetSuccess() throws Exception {
        given(clinicService.findPetById(1))
                .willReturn(petMapper.toPet(pets.get(0)));

        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rosy"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetNotFound() throws Exception {
        given(clinicService.findPetById(999)).willReturn(null);

        mockMvc.perform(get("/api/pets/999"))
                .andExpect(status().isNotFound());
    }

    // ---------- GET ALL PETS ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetAllPetsSuccess() throws Exception {
        Collection<Pet> petCollection = petMapper.toPets(pets);
        given(clinicService.findAllPets()).willReturn(petCollection);

        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Rosy"))
                .andExpect(jsonPath("$[1].name").value("Jewel"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetAllPetsNotFound() throws Exception {
        given(clinicService.findAllPets()).willReturn(new ArrayList<>());

        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isNotFound());
    }

    // ---------- UPDATE PET ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testUpdatePetSuccess() throws Exception {
        given(clinicService.findPetById(1))
                .willReturn(petMapper.toPet(pets.get(0)));

        pets.get(0).setName("Rosy Updated");

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        String json = mapper.writeValueAsString(pets.get(0));

        mockMvc.perform(put("/api/pets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());
    }

    // ---------- DELETE PET ----------

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testDeletePetSuccess() throws Exception {
        given(clinicService.findPetById(1))
                .willReturn(petMapper.toPet(pets.get(0)));

        mockMvc.perform(delete("/api/pets/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testDeletePetNotFound() throws Exception {
        given(clinicService.findPetById(999)).willReturn(null);

        mockMvc.perform(delete("/api/pets/999"))
                .andExpect(status().isNotFound());
    }
}
