package vivlio.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import vivlio.config.SecurityConfig;
import vivlio.controller.BooksController;
import vivlio.controller.ClosedDaysController;
import vivlio.controller.FinesController;
import vivlio.controller.LoansController;
import vivlio.controller.MembersController;
import vivlio.controller.MembershipsController;
import vivlio.service.*;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BooksController.class, MembersController.class, LoansController.class,
        FinesController.class, MembershipsController.class, ClosedDaysController.class})
@Import(SecurityConfig.class)
@ImportAutoConfiguration(MessageSourceAutoConfiguration.class)
@EnableSpringDataWebSupport
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BooksService booksService;
    @MockitoBean
    private MembersService membersService;
    @MockitoBean
    private LoansService loansService;
    @MockitoBean
    private FinesService finesService;
    @MockitoBean
    private MembershipsService membershipsService;
    @MockitoBean
    private ClosedDaysService closedDaysService;

    private static final String CLOSED_DAY_BODY = "{\"day\":\"2026-12-31\",\"name\":\"New Year Eve\"}";

    private static ResultMatcher passesSecurity() {
        return status().is(allOf(not(401), not(403)));
    }

    @Test
    void unauthorizedCannotSeeBooks() throws Exception {
        mockMvc.perform(get("/api/books").param("title", "TITLE"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotSeeOneBook() throws Exception {
        mockMvc.perform(get("/api/books/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotCreateBooks() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotSeeMembers() throws Exception {
        mockMvc.perform(get("/api/members/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotCheckOutBooks() throws Exception {
        mockMvc.perform(post("/api/loans/member/1/book/10")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotCheckInBooks() throws Exception {
        mockMvc.perform(patch("/api/loans/member/1/book/10")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotPayFines() throws Exception {
        mockMvc.perform(patch("/api/fines/pay/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotSeeMemberships() throws Exception {
        mockMvc.perform(get("/api/memberships")).andExpect(status().isUnauthorized());
    }

    @Test
    void unauthorizedCannotSeeClosedDays() throws Exception {
        mockMvc.perform(get("/api/closed-days")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("librarian", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void librarianCanSeeBooks() throws Exception {
        mockMvc.perform(get("/api/books").param("title", "TITLE")
                .with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanSeeOneBook() throws Exception {
        mockMvc.perform(get("/api/books/1").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanSeeMembers() throws Exception {
        mockMvc.perform(get("/api/members/1").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanRegisterMembers() throws Exception {
        mockMvc.perform(post("/api/members").with(user("librarian").roles("LIBRARIAN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(passesSecurity());
    }

    @Test
    void librarianCanEditMembers() throws Exception {
        mockMvc.perform(patch("/api/members/1").with(user("librarian").roles("LIBRARIAN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(passesSecurity());
    }

    @Test
    void librarianCanCheckOutBooks() throws Exception {
        mockMvc.perform(post("/api/loans/member/1/book/10").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanCheckInBooks() throws Exception {
        mockMvc.perform(patch("/api/loans/member/1/book/10").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanSeeLoanHistory() throws Exception {
        mockMvc.perform(get("/api/loans/member/1").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanSeeFines() throws Exception {
        mockMvc.perform(get("/api/fines/member/1").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanPayFines() throws Exception {
        mockMvc.perform(patch("/api/fines/pay/1").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCanRenewSubscriptions() throws Exception {
        mockMvc.perform(patch("/api/members/1/renew").param("membershipType", "BRONZE")
                .with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());    }

    @Test
    void librarianCanSeeMemberships() throws Exception {
        mockMvc.perform(get("/api/memberships").with(user("librarian").roles("LIBRARIAN"))).andExpect(status().isOk());
    }

    @Test
    void librarianCannotCreateBooks() throws Exception {
        mockMvc.perform(post("/api/books").with(user("librarian").roles("LIBRARIAN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotChangeBooks() throws Exception {
        mockMvc.perform(patch("/api/books/1").with(user("librarian").roles("LIBRARIAN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotDeleteBooks() throws Exception {
        mockMvc.perform(delete("/api/books/1").with(user("librarian").roles("LIBRARIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotDeleteMembers() throws Exception {
        mockMvc.perform(delete("/api/members/1").with(user("librarian").roles("LIBRARIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotChangeMemberships() throws Exception {
        mockMvc.perform(patch("/api/memberships/BRONZE").with(user("librarian").roles("LIBRARIAN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotManageClosedDays() throws Exception {
        mockMvc.perform(post("/api/closed-days").with(user("librarian").roles("LIBRARIAN"))
                        .contentType(MediaType.APPLICATION_JSON).content(CLOSED_DAY_BODY)).andExpect(status().isForbidden());
    }

    @Test
    void librarianCannotSeeClosedDays() throws Exception {
        mockMvc.perform(get("/api/closed-days").with(user("librarian").roles("LIBRARIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanSeeBooks() throws Exception {
        mockMvc.perform(get("/api/books").param("title", "TITLE")
                .with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void adminCanCreateBooks() throws Exception {
        mockMvc.perform(post("/api/books").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(passesSecurity());
    }

    @Test
    void adminCanChangeBooks() throws Exception {
        mockMvc.perform(patch("/api/books/1").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(passesSecurity());
    }

    @Test
    void adminCanDeleteBooks() throws Exception {
        mockMvc.perform(delete("/api/books/1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanDeleteMembers() throws Exception {
        mockMvc.perform(delete("/api/members/1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanDoLibrariansWork() throws Exception {
        mockMvc.perform(patch("/api/fines/pay/1").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(get("/api/members/1").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(post("/api/loans/member/1/book/10").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mockMvc.perform(patch("/api/loans/member/1/book/10").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void adminCanSeeMemberships() throws Exception {
        mockMvc.perform(get("/api/memberships").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanChangeMemberships() throws Exception {
        mockMvc.perform(patch("/api/memberships/BRONZE").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isOk());
    }

    @Test
    void adminCanManageClosedDays() throws Exception {
        mockMvc.perform(post("/api/closed-days").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(CLOSED_DAY_BODY)).andExpect(status().isOk());
        mockMvc.perform(delete("/api/closed-days/2026-12-31").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}