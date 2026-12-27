package com.training.gym.controller;

import com.training.gym.exception.GlobalExceptionHandler;
import com.training.gym.facade.GymCrmFacade;
import com.training.gym.web.controller.TrainingController;
import com.training.gym.web.dto.request.CreateTrainingRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrainingControllerMockMvcTest {
    private final GymCrmFacade facade = mock(GymCrmFacade.class);
    MockMvc mvc;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new TrainingController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator).build();
    }

    private String body() {
        return "{\"traineeUsername\":\"james.bond\",\"trainerUsername\":\"mike.son\",\"trainingName\":\"Yoga\",\"date\":\"" + LocalDate.now().plusDays(2) + "\",\"duration\":" + (long) -1 + "}";
    }

    @Test
    void createTrainingReturns200() throws Exception {
        // Arrange
        CreateTrainingRequest trainingRequest = new CreateTrainingRequest(
                "james.bond",
                "mike.son",
                "Health",
                1L,
                LocalDate.now().plusDays(2),
                60L);

        // Act Assert
        mvc.perform(post("/api/v1/trainings")
                        .with(jwt()
                                .jwt(token -> token.subject("james.bond")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(trainingRequest)))
                .andExpect(status().isOk());

        verify(facade).createTraining(any());
    }

    @Test
    void createTrainingRejectsNegativeDuration() throws Exception {
        // Arrange
        mvc.perform(post("/api/v1/trainings").contentType(MediaType.APPLICATION_JSON)
                        .content(body()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }
}
