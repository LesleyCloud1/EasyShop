package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.yearup.data.ProductDao;
import org.yearup.security.*;
import org.yearup.security.jwt.TokenProvider;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductsController.class)
@Import({WebSecurityConfig.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
class AuthorizationTest {
    @Autowired MockMvc mvc;
    @MockBean ProductDao products;
    @MockBean TokenProvider tokens;
    @MockBean UserModelDetailsService users;

    @Test void catalogIsPublic() throws Exception {
        mvc.perform(get("/products")).andExpect(status().isOk());
    }
    @Test void anonymousCannotCreateProduct() throws Exception {
        mvc.perform(post("/products").contentType("application/json").content("{}"))
            .andExpect(status().isUnauthorized());
    }
    @Test @WithMockUser(roles="USER") void ordinaryUserCannotCreateProduct() throws Exception {
        mvc.perform(post("/products").contentType("application/json").content("{}"))
            .andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="ADMIN") void administratorCanCreateProduct() throws Exception {
        mvc.perform(post("/products").contentType("application/json").content("{}"))
            .andExpect(status().isOk());
    }
    @Test void missingProductReturns404() throws Exception {
        mvc.perform(get("/products/999999")).andExpect(status().isNotFound());
    }
}
