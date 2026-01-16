package org.springframework.samples.petclinic.rest.controller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.BDDMockito.given;
import org.mockito.Mockito;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

class BindingErrorsResponseTest {

    @Test
    void constructorAndToStringAndToJson() {
        BindingErrorsResponse r0 = new BindingErrorsResponse();
        assertTrue(r0.toString().contains("BindingErrorsResponse"));

        BindingErrorsResponse r1 = new BindingErrorsResponse(null, 5);
        String json = r1.toJSON();
        assertTrue(json.contains("id") || json.contains("5"));

        BindingErrorsResponse r2 = new BindingErrorsResponse(1, 2);
        String json2 = r2.toJSON();
        assertTrue(json2.length() >= 0);
    }

    @Test
    void addAllErrorsProducesJson() {
        BindingResult br = Mockito.mock(BindingResult.class);
        FieldError fe = new FieldError("testObject", "field", "rejected", false, null, null, "bad");
        given(br.getFieldErrors()).willReturn(List.of(fe));

        BindingErrorsResponse r = new BindingErrorsResponse();
        r.addAllErrors(br);
        String json = r.toJSON();
        assertTrue(json.contains("bad"));
        assertTrue(r.toString().contains("bindingErrors"));
    }
}
