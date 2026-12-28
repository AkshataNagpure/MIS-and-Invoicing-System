package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.codeb.mis.auth.JwtService;
import com.codeb.mis.auth.email.EmailDeliveryService;
import com.codeb.mis.chain.CustomerChain;
import com.codeb.mis.chain.CustomerChainRepository;
import com.codeb.mis.group.CustomerGroup;
import com.codeb.mis.group.CustomerGroupRepository;
import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.user.UserStatus;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:chain_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class ChainManagementTests {

    private static final String GSTIN_1 = "27AABCU9603R1ZM";
    private static final String GSTIN_2 = "29ABCDE1234F1Z5";
    private static final String GSTIN_3 = "07AAACP1234A1Z9";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerGroupRepository groupRepository;

    @Autowired
    private CustomerChainRepository chainRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @Test
    void createChainValidatesNormalizesSavesAndUpdatesSummary() throws Exception {
        String adminToken = tokenFor("cm-create-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Hospitality Group"));
        CustomerGroup inactiveGroup = groupRepository.saveAndFlush(new CustomerGroup("Archived Group"));
        inactiveGroup.deactivate();
        groupRepository.saveAndFlush(inactiveGroup);

        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "companyName": "  Acme Hospitality Pvt Ltd  ",
                          "gstnNo": "  27aabcu9603r1zm  ",
                          "groupId": %d
                        }
                        """.formatted(group.getGroupId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chainId").isNumber())
                .andExpect(jsonPath("$.companyName").value("Acme Hospitality Pvt Ltd"))
                .andExpect(jsonPath("$.gstnNo").value(GSTIN_1))
                .andExpect(jsonPath("$.groupId").value(group.getGroupId()))
                .andExpect(jsonPath("$.groupName").value("Hospitality Group"))
                .andExpect(jsonPath("$.groupActive").value(true))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        mockMvc.perform(get("/api/admin/chains/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGroups").value(2))
                .andExpect(jsonPath("$.totalChains").value(1));

        mockMvc.perform(get("/api/admin/chains/groups")
                .param("activeOnly", "true")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].groupName").value("Hospitality Group"));
    }

    @Test
    void createChainRejectsInvalidFieldsBadGstinAndInactiveGroup() throws Exception {
        String adminToken = tokenFor("cm-val-admin@example.com", Role.ADMIN);
        CustomerGroup active = groupRepository.saveAndFlush(new CustomerGroup("Active Group"));
        CustomerGroup inactive = groupRepository.saveAndFlush(new CustomerGroup("Inactive Group"));
        inactive.deactivate();
        groupRepository.saveAndFlush(inactive);

        // Missing fields
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"   ","gstnNo":"","groupId":null}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.companyName").exists())
                .andExpect(jsonPath("$.fieldErrors.gstnNo").exists())
                .andExpect(jsonPath("$.fieldErrors.groupId").exists());

        // Invalid GSTIN format
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Bad GST Co","gstnNo":"INVALID12345","groupId":%d}
                        """.formatted(active.getGroupId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Enter a valid 15-character GSTN number (e.g., 27AABCU9603R1ZM)."));

        // Inactive group rejected
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Blocked Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_1, inactive.getGroupId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Only active groups can be selected when adding a company."));

        // Missing group rejected
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"No Group Co","gstnNo":"%s","groupId":99999}
                        """.formatted(GSTIN_1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected group was not found."));
    }

    @Test
    void createRejectsDuplicateGstnAcrossActiveAndInactiveChainsAndDbEnforcesUniqueness() throws Exception {
        String adminToken = tokenFor("cm-dup-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Retail Group"));
        CustomerChain activeChain = chainRepository.saveAndFlush(new CustomerChain("First Co", GSTIN_1, group));
        CustomerChain inactiveChain = chainRepository.saveAndFlush(new CustomerChain("Old Co", GSTIN_2, group));
        inactiveChain.deactivate();
        chainRepository.saveAndFlush(inactiveChain);

        // Case-insensitive duplicate against active chain
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Dup Active Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_1.toLowerCase(), group.getGroupId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "GSTN number already exists. Please enter a unique GSTN number."));

        // Duplicate against inactive chain
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Dup Inactive Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_2, group.getGroupId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "GSTN number already exists. Please enter a unique GSTN number."));

        assertNotNull(activeChain.getChainId());
        assertThrows(
                DataIntegrityViolationException.class,
                () -> chainRepository.saveAndFlush(new CustomerChain("Direct DB Dup", GSTIN_1, group)));
    }

    @Test
    void updateChainChangesFieldsPreservesIdCreatedAtAndStatusAndEnforcesRules() throws Exception {
        String adminToken = tokenFor("cm-upd-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group A"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group B"));
        CustomerGroup inactiveGroup = groupRepository.saveAndFlush(new CustomerGroup("Inactive Group"));
        inactiveGroup.deactivate();
        groupRepository.saveAndFlush(inactiveGroup);

        CustomerChain first = chainRepository.saveAndFlush(new CustomerChain("Alpha Co", GSTIN_1, groupA));
        chainRepository.saveAndFlush(new CustomerChain("Beta Co", GSTIN_2, groupA));

        Integer originalId = first.getChainId();
        LocalDateTime originalCreatedAt = first.getCreatedAt();
        LocalDateTime originalUpdatedAt = first.getUpdatedAt();

        Thread.sleep(25);

        // Retaining same GSTN while renaming & changing to active Group B succeeds
        mockMvc.perform(put("/api/admin/chains/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Alpha Co Updated","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_1.toLowerCase(), groupB.getGroupId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chainId").value(originalId))
                .andExpect(jsonPath("$.companyName").value("Alpha Co Updated"))
                .andExpect(jsonPath("$.gstnNo").value(GSTIN_1))
                .andExpect(jsonPath("$.groupId").value(groupB.getGroupId()))
                .andExpect(jsonPath("$.groupName").value("Group B"))
                .andExpect(jsonPath("$.active").value(true));

        CustomerChain reloaded = chainRepository.findWithGroupByChainId(originalId).orElseThrow();
        assertEquals(originalId, reloaded.getChainId());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());
        assertTrue(reloaded.getUpdatedAt().isAfter(originalUpdatedAt));
        assertTrue(reloaded.isActive());

        // Changing to another chain's GSTN fails
        mockMvc.perform(put("/api/admin/chains/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Alpha Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_2, groupB.getGroupId())))
                .andExpect(status().isConflict());

        // Changing to an inactive group fails
        mockMvc.perform(put("/api/admin/chains/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Alpha Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_3, inactiveGroup.getGroupId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Only active groups can be selected when changing a company's group."));
    }

    @Test
    void filterChainsByGroupReturnsOnlyMatchingRecordsAndEmptyResults() throws Exception {
        String adminToken = tokenFor("cm-filter-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group One"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group Two"));
        CustomerGroup emptyGroup = groupRepository.saveAndFlush(new CustomerGroup("Empty Group"));

        chainRepository.saveAndFlush(new CustomerChain("One Co", GSTIN_1, groupA));
        chainRepository.saveAndFlush(new CustomerChain("Two Co", GSTIN_2, groupB));

        mockMvc.perform(get("/api/admin/chains")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/admin/chains")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].companyName").value("One Co"))
                .andExpect(jsonPath("$[0].groupName").value("Group One"));

        mockMvc.perform(get("/api/admin/chains")
                .param("groupId", String.valueOf(emptyGroup.getGroupId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deactivateChainSoftDeletesPreservesRecordAndBlocksGroupDeactivationAndDeleteMethod() throws Exception {
        String adminToken = tokenFor("cm-deact-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Parent Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Target Co", GSTIN_1, group));
        Integer chainId = chain.getChainId();
        LocalDateTime createdAt = chain.getCreatedAt();
        LocalDateTime initialUpdatedAt = chain.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(patch("/api/admin/chains/" + chainId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chainId").value(chainId))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.gstnNo").value(GSTIN_1));

        CustomerChain persisted = chainRepository.findWithGroupByChainId(chainId).orElseThrow();
        assertFalse(persisted.isActive());
        assertEquals("Target Co", persisted.getCompanyName());
        assertEquals(GSTIN_1, persisted.getGstnNo());
        assertEquals(createdAt, persisted.getCreatedAt());
        assertTrue(persisted.getUpdatedAt().isAfter(initialUpdatedAt));
        assertNotEquals(0, chainRepository.count());

        // Deactivating again fails
        mockMvc.perform(patch("/api/admin/chains/" + chainId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This company is already inactive."));

        // Reactivate via dedicated endpoint
        LocalDateTime inactiveUpdatedAt = chainRepository.findWithGroupByChainId(chainId).orElseThrow().getUpdatedAt();
        Thread.sleep(25);
        mockMvc.perform(patch("/api/admin/chains/" + chainId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chainId").value(chainId))
                .andExpect(jsonPath("$.active").value(true));

        CustomerChain reactivated = chainRepository.findWithGroupByChainId(chainId).orElseThrow();
        assertTrue(reactivated.isActive());
        assertEquals(createdAt, reactivated.getCreatedAt());
        assertTrue(reactivated.getUpdatedAt().isAfter(inactiveUpdatedAt));

        // Activating again fails
        mockMvc.perform(patch("/api/admin/chains/" + chainId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This company is already active."));

        // Permanent delete endpoint does not exist
        mockMvc.perform(delete("/api/admin/chains/" + chainId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isMethodNotAllowed());

        // Assignment 2 rule preserved: parent group cannot be deactivated while linked to a chain
        mockMvc.perform(patch("/api/groups/" + group.getGroupId() + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This group cannot be deactivated because it is associated with one or more chains."));
    }

    @Test
    void chainEndpointsRequireAdminRoleAndHandleInvalidIds() throws Exception {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Secure Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Secure Co", GSTIN_1, group));
        String salesToken = tokenFor("cm-sales@example.com", Role.SALES_PERSON);
        String adminToken = tokenFor("cm-sec-admin@example.com", Role.ADMIN);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/admin/chains")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/chains/summary")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/chains/groups")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/chains")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"X","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_2, group.getGroupId())))
                .andExpect(status().isUnauthorized());

        // SALES_PERSON -> 403
        mockMvc.perform(get("/api/admin/chains")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/chains/summary")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/chains/groups")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/chains/" + chain.getChainId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/chains")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Sales Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_2, group.getGroupId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/chains/" + chain.getChainId())
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"companyName":"Sales Co","gstnNo":"%s","groupId":%d}
                        """.formatted(GSTIN_1, group.getGroupId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/chains/" + chain.getChainId() + "/deactivate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/chains/" + chain.getChainId() + "/activate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());

        // Invalid / missing IDs for ADMIN
        mockMvc.perform(get("/api/admin/chains/not-a-number")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/admin/chains/99999")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Company was not found."));
    }

    private String tokenFor(String email, Role role) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> userRepository.saveAndFlush(new User(
                        role.name(),
                        email,
                        passwordEncoder.encode("StrongPass1!"),
                        role,
                        UserStatus.ACTIVE)));
        return jwtService.generateToken(user);
    }
}
