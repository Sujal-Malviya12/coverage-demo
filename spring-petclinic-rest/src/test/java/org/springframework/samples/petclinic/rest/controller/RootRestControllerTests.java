package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.servlet.http.HttpServletResponse;

class RootRestControllerTests {

    @Test
    void redirectToSwaggerInvokesSendRedirect() throws Exception {
        RootRestController controller = new RootRestController();
        ReflectionTestUtils.setField(controller, "servletContextPath", "/ctx");

        HttpServletResponse response = mock(HttpServletResponse.class);

        controller.redirectToSwagger(response);

        verify(response).sendRedirect("/ctx/swagger-ui/index.html");
    }
}
