package com.copmap;

import com.copmap.controller.OperationController;
import com.copmap.dto.OperationDTO;
import com.copmap.entity.Operation;
import com.copmap.entity.OperationType;
import com.copmap.service.OperationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OperationController.class)
@AutoConfigureMockMvc(addFilters = false)
class OperationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OperationService operationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createOperation_returnsOk() throws Exception {
        OperationDTO dto = new OperationDTO(
                OperationType.PATROL,
                "{\"type\":\"Polygon\",\"coordinates\":[]}",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        Operation op = new Operation();
        op.setId(UUID.randomUUID());
        Mockito.when(operationService.create(Mockito.any())).thenReturn(op);

        mockMvc.perform(post("/operations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }
}

