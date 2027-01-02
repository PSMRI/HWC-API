/*
* AMRIT – Accessible Medical Records via Integrated Technology
* Integrated EHR (Electronic Health Records) Solution
*
* Copyright (C) "Piramal Swasthya Management and Research Institute"
*
* This file is part of AMRIT.
*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see https://www.gnu.org/licenses/.
*/
package com.iemr.hwc.controller.common.main;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.iemr.hwc.service.common.transaction.CommonServiceImpl;

/**
 * Tests the HTTP response contract for beneficiary history.
 *
 * @author Adesh Deshmukh
 */
@ExtendWith(MockitoExtension.class)
class WorklistControllerTest {

    @Mock
    private CommonServiceImpl commonService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        WorklistController controller = new WorklistController();
        controller.setCommonServiceImpl(commonService);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"benRegID\":null}", "{\"benRegID\":\"invalid\"}", "{\"benRegID\":"})
    void getBenPastHistoryRejectsInvalidRequest(String requestBody) throws Exception {
        requestHistory(requestBody)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errorMessage").value("Invalid request"));

        verifyNoInteractions(commonService);
    }

    @Test
    void getBenPastHistoryReturnsEmptyHistory() throws Exception {
        when(commonService.getBenPastHistoryData(42L)).thenReturn("{\"columns\":[],\"data\":[]}");

        requestHistory("{\"benRegID\":42}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.columns").isArray())
                .andExpect(jsonPath("$.data.data.length()").value(0));
    }

    @Test
    void getBenPastHistoryReturnsPopulatedHistoryForStringId() throws Exception {
        when(commonService.getBenPastHistoryData(42L)).thenReturn("""
                {
                  "columns": [{"columnName": "Illness Type", "keyName": "Illness_Type"}],
                  "data": [{"Illness_Type": "Synthetic asthma"}]
                }
                """);

        requestHistory("{\"benRegID\":\"42\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.columns[0].columnName").value("Illness Type"))
                .andExpect(jsonPath("$.data.columns[0].keyName").value("Illness_Type"))
                .andExpect(jsonPath("$.data.data.length()").value(1))
                .andExpect(jsonPath("$.data.data[0].Illness_Type").value("Synthetic asthma"));
    }

    @Test
    void getBenPastHistoryReturnsServerErrorWhenServiceFails() throws Exception {
        when(commonService.getBenPastHistoryData(42L)).thenThrow(new IllegalStateException("Synthetic failure"));

        requestHistory("{\"benRegID\":42}")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.statusCode").value(5000))
                .andExpect(jsonPath("$.errorMessage").value("Error while getting illness and surgery history"));
    }

    private ResultActions requestHistory(String body) throws Exception {
        return mvc.perform(post("/common/getBenPastHistory")
                .header("Authorization", "test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
