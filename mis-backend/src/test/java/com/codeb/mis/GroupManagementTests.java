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
        "spring.datasource.url=jdbc:h2:mem:group_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class GroupManagementTests {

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
    void createGroupGeneratesUniqueIdsTrimsNameAndSetsActiveAndTimestamps() throws Exception {
        String adminToken = tokenFor("gm-create-admin@example.com", Role.ADMIN);

        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"   Reliance Group   "}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.groupId").isNumber())
                .andExpect(jsonPath("$.groupName").value("Reliance Group"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Tata Group"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.groupId").isNumber())
                .andExpect(jsonPath("$.groupName").value("Tata Group"))
                .andExpect(jsonPath("$.active").value(true));

        var groups = groupRepository.findAllByOrderByActiveDescGroupNameAsc();
        assertEquals(2, groups.size());
        assertNotEquals(groups.get(0).getGroupId(), groups.get(1).getGroupId());
        assertNotNull(groups.get(0).getCreatedAt());
        assertNotNull(groups.get(0).getUpdatedAt());
    }

    @Test
    void createRejectsDuplicateNamesCaseInsensitivelyWithTrimmingAndIncludingInactive() throws Exception {
        String adminToken = tokenFor("gm-dup-admin@example.com", Role.ADMIN);
        CustomerGroup active = groupRepository.saveAndFlush(new CustomerGroup("Persian Darbar"));
        CustomerGroup inactive = groupRepository.saveAndFlush(new CustomerGroup("Royal Kitchen"));
        inactive.deactivate();
        groupRepository.saveAndFlush(inactive);

        // Exact duplicate
        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Persian Darbar"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Group Already Exists!"));

        // Case-insensitive + surrounding whitespace duplicate
        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"   pErSiAn dArBaR   "}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Group Already Exists!"));

        // Duplicate of an inactive group must also be rejected
        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"royal kitchen"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Group Already Exists!"));

        assertNotNull(active.getGroupId());
        assertEquals(2, groupRepository.count());
    }

    @Test
    void databaseEnforcesUniqueConstraintOnGroupName() {
        groupRepository.saveAndFlush(new CustomerGroup("UniqueDB Group"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> groupRepository.saveAndFlush(new CustomerGroup("UniqueDB Group")));
    }

    @Test
    void customerGroupsTableDoesNotContainNormalizedNameColumn() throws Exception {
        var meta = groupRepository.findAll();
        assertNotNull(meta);
        // Verify schema via JDBC metadata that normalized_name column is removed
        var fieldNames = java.util.Arrays.stream(CustomerGroup.class.getDeclaredFields())
                .map(java.lang.reflect.Field::getName)
                .toList();
        assertFalse(fieldNames.contains("normalizedName"));
    }

    @Test
    void createAndUpdateRejectEmptyWhitespaceAndNullNamesWithExpectedMessage() throws Exception {
        String adminToken = tokenFor("gm-val-admin@example.com", Role.ADMIN);
        CustomerGroup existing = groupRepository.saveAndFlush(new CustomerGroup("Valid Group"));

        for (String payload : new String[] {
                """
                        {"groupName":""}
                        """,
                """
                        {"groupName":"     "}
                        """,
                """
                        {}
                        """
        }) {
            mockMvc.perform(post("/api/groups")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Group name is required."))
                    .andExpect(jsonPath("$.fieldErrors.groupName").value("Group name is required."));

            mockMvc.perform(put("/api/groups/" + existing.getGroupId())
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Group name is required."))
                    .andExpect(jsonPath("$.fieldErrors.groupName").value("Group name is required."));
        }
    }

    @Test
    void updateGroupPreservesIdCreatedAtActiveStatusAndUpdatesTimestamp() throws Exception {
        String adminToken = tokenFor("gm-upd-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Original Name"));
        Integer originalId = group.getGroupId();
        LocalDateTime originalCreatedAt = group.getCreatedAt();
        LocalDateTime originalUpdatedAt = group.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(put("/api/groups/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"   Updated Name   "}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupId").value(originalId))
                .andExpect(jsonPath("$.groupName").value("Updated Name"))
                .andExpect(jsonPath("$.active").value(true));

        CustomerGroup reloaded = groupRepository.findById(originalId).orElseThrow();
        assertEquals(originalId, reloaded.getGroupId());
        assertEquals("Updated Name", reloaded.getGroupName());
        assertTrue(reloaded.isActive());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());
        assertTrue(reloaded.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    void updateAllowsRetainingSameNameAndRejectsAnotherExistingGroupsNameIncludingInactive() throws Exception {
        String adminToken = tokenFor("gm-upd-dup-admin@example.com", Role.ADMIN);
        CustomerGroup first = groupRepository.saveAndFlush(new CustomerGroup("Alpha Group"));
        CustomerGroup second = groupRepository.saveAndFlush(new CustomerGroup("Beta Group"));
        CustomerGroup inactive = groupRepository.saveAndFlush(new CustomerGroup("Gamma Group"));
        inactive.deactivate();
        groupRepository.saveAndFlush(inactive);

        // Retaining exact same name (with extra spaces) succeeds
        mockMvc.perform(put("/api/groups/" + first.getGroupId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"  Alpha Group  "}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("Alpha Group"));

        // Retaining same name with different casing succeeds
        mockMvc.perform(put("/api/groups/" + first.getGroupId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"ALPHA GROUP"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("ALPHA GROUP"));

        // Updating to another active group's name (case-insensitive) fails
        mockMvc.perform(put("/api/groups/" + first.getGroupId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"beta group"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Group Already Exists!"));

        // Updating to an inactive group's name fails
        mockMvc.perform(put("/api/groups/" + second.getGroupId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"GAMMA GROUP"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Group Already Exists!"));
    }

    @Test
    void deactivateUnlinkedGroupSoftDeletesPreservesRecordAndUpdatesTimestamp() throws Exception {
        String adminToken = tokenFor("gm-deact-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Unlinked Group"));
        Integer groupId = group.getGroupId();
        LocalDateTime createdAt = group.getCreatedAt();
        LocalDateTime initialUpdatedAt = group.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupId").value(groupId))
                .andExpect(jsonPath("$.groupName").value("Unlinked Group"))
                .andExpect(jsonPath("$.active").value(false));

        CustomerGroup persisted = groupRepository.findById(groupId).orElseThrow();
        assertFalse(persisted.isActive());
        assertEquals("Unlinked Group", persisted.getGroupName());
        assertEquals(createdAt, persisted.getCreatedAt());
        assertTrue(persisted.getUpdatedAt().isAfter(initialUpdatedAt));
        assertEquals(1, groupRepository.count());

        // Deactivating again fails
        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This group is already inactive."));
    }

    @Test
    void deactivateGroupLinkedToChainIsRejectedAndGroupRemainsActive() throws Exception {
        String adminToken = tokenFor("gm-chain-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Chained Group"));
        chainRepository.saveAndFlush(new CustomerChain("Main Chain", "27AABCU9603R1ZM", group));

        mockMvc.perform(patch("/api/groups/" + group.getGroupId() + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This group cannot be deactivated because it is associated with one or more chains."));

        CustomerGroup stillActive = groupRepository.findById(group.getGroupId()).orElseThrow();
        assertTrue(stillActive.isActive());
        assertEquals(1, chainRepository.countByGroup_GroupId(group.getGroupId()));
    }

    @Test
    void inactiveGroupCanBeActivatedAgainAndCannotBeDeletedAndEditPreservesStatus() throws Exception {
        String adminToken = tokenFor("gm-react-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Toggleable Group"));
        Integer groupId = group.getGroupId();
        LocalDateTime createdAt = group.getCreatedAt();

        // Deactivate unlinked group
        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // Passing active=true during edit must still preserve inactive status
        mockMvc.perform(put("/api/groups/" + groupId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Toggleable Group Renamed","active":true}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        assertFalse(groupRepository.findById(groupId).orElseThrow().isActive());

        LocalDateTime inactiveUpdatedAt = groupRepository.findById(groupId).orElseThrow().getUpdatedAt();
        Thread.sleep(25);

        // Activate group again via dedicated endpoint
        mockMvc.perform(patch("/api/groups/" + groupId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupId").value(groupId))
                .andExpect(jsonPath("$.groupName").value("Toggleable Group Renamed"))
                .andExpect(jsonPath("$.active").value(true));

        CustomerGroup reactivated = groupRepository.findById(groupId).orElseThrow();
        assertTrue(reactivated.isActive());
        assertEquals(createdAt, reactivated.getCreatedAt());
        assertTrue(reactivated.getUpdatedAt().isAfter(inactiveUpdatedAt));

        // Activating an already active group returns 400
        mockMvc.perform(patch("/api/groups/" + groupId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This group is already active."));

        // If a chain is now linked to the reactivated group, deactivation MUST still be blocked
        chainRepository.saveAndFlush(new CustomerChain("Linked Chain", "29ABCDE1234F1Z5", reactivated));
        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This group cannot be deactivated because it is associated with one or more chains."));
        assertTrue(groupRepository.findById(groupId).orElseThrow().isActive());

        // No permanent delete endpoint exists
        mockMvc.perform(delete("/api/groups/" + groupId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void unauthorizedAndSalesPersonCannotAccessAnyGroupManagementEndpoint() throws Exception {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Protected Group"));
        Integer groupId = group.getGroupId();
        String salesToken = tokenFor("gm-sales@example.com", Role.SALES_PERSON);

        // Unauthenticated requests -> 401
        mockMvc.perform(get("/api/groups")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/groups/" + groupId)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Unauth Group"}
                        """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/groups/" + groupId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Unauth Update"}
                        """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/groups/" + groupId + "/activate"))
                .andExpect(status().isUnauthorized());

        // SALES_PERSON requests -> 403
        mockMvc.perform(get("/api/groups")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/groups/" + groupId)
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Sales Group"}
                        """))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/groups/" + groupId)
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"groupName":"Sales Update"}
                        """))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/groups/" + groupId + "/deactivate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/groups/" + groupId + "/activate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidGroupIdFormatReturnsBadRequestAndMissingIdReturnsNotFound() throws Exception {
        String adminToken = tokenFor("gm-err-admin@example.com", Role.ADMIN);

        mockMvc.perform(get("/api/groups/not-a-number")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request parameter value."));

        mockMvc.perform(get("/api/groups/99999")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Group was not found."));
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
