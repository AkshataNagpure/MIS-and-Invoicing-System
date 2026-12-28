package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import com.codeb.mis.brand.Brand;
import com.codeb.mis.brand.BrandRepository;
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
        "spring.datasource.url=jdbc:h2:mem:brand_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class BrandManagementTests {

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
    private BrandRepository brandRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @Test
    void createMultipleBrandsLinksCompanyAndGroupAndUpdatesSummaryCounts() throws Exception {
        String adminToken = tokenFor("bm-create-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Hospitality Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Acme Hospitality", GSTIN_1, group));

        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"  Brand Alpha  ","chainId":%d}
                        """.formatted(chain.getChainId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brandId").isNumber())
                .andExpect(jsonPath("$.brandName").value("Brand Alpha"))
                .andExpect(jsonPath("$.chainId").value(chain.getChainId()))
                .andExpect(jsonPath("$.companyName").value("Acme Hospitality"))
                .andExpect(jsonPath("$.groupId").value(group.getGroupId()))
                .andExpect(jsonPath("$.groupName").value("Hospitality Group"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"Brand Beta","chainId":%d}
                        """.formatted(chain.getChainId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brandName").value("Brand Beta"));

        mockMvc.perform(get("/api/admin/brands/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGroups").value(1))
                .andExpect(jsonPath("$.totalChains").value(1))
                .andExpect(jsonPath("$.totalBrands").value(2));

        mockMvc.perform(get("/api/admin/brands/companies")
                .param("activeOnly", "true")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Acme Hospitality"));

        mockMvc.perform(get("/api/admin/brands/groups")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void createValidatesBlankMaxLengthInactiveCompanyMissingCompanyAndDuplicate() throws Exception {
        String adminToken = tokenFor("bm-val-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Retail Group"));
        CustomerChain activeChain = chainRepository.saveAndFlush(new CustomerChain("Active Co", GSTIN_1, group));
        CustomerChain inactiveChain = chainRepository.saveAndFlush(new CustomerChain("Inactive Co", GSTIN_2, group));
        inactiveChain.deactivate();
        chainRepository.saveAndFlush(inactiveChain);

        Brand existing = brandRepository.saveAndFlush(new Brand("Existing Brand", activeChain));
        Brand inactiveBrand = brandRepository.saveAndFlush(new Brand("Old Brand", activeChain));
        inactiveBrand.deactivate();
        brandRepository.saveAndFlush(inactiveBrand);

        // Blank & missing fields
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"   ","chainId":null}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.brandName").exists())
                .andExpect(jsonPath("$.fieldErrors.chainId").exists());

        // Exceeds 50 characters
        String tooLong = "A".repeat(51);
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"%s","chainId":%d}
                        """.formatted(tooLong, activeChain.getChainId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Brand name must not exceed 50 characters."));

        // Inactive company rejected
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"New Brand","chainId":%d}
                        """.formatted(inactiveChain.getChainId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Only active companies can be selected when adding a brand."));

        // Missing company rejected
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"New Brand","chainId":99999}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected company was not found."));

        // Case-insensitive duplicate under same company
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"existing brand","chainId":%d}
                        """.formatted(activeChain.getChainId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Brand already exists for the selected company."));

        // Duplicate of inactive brand under same company
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"OLD BRAND","chainId":%d}
                        """.formatted(activeChain.getChainId())))
                .andExpect(status().isConflict());

        // DB unique constraint
        assertThrows(
                DataIntegrityViolationException.class,
                () -> brandRepository.saveAndFlush(new Brand(existing.getBrandName(), activeChain)));
    }

    @Test
    void updateBrandChangesNameAndCompanyPreservesIdCreatedAtAndStatus() throws Exception {
        String adminToken = tokenFor("bm-upd-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Group One"));
        CustomerChain chainA = chainRepository.saveAndFlush(new CustomerChain("Company A", GSTIN_1, group));
        CustomerChain chainB = chainRepository.saveAndFlush(new CustomerChain("Company B", GSTIN_2, group));
        CustomerChain inactiveChain = chainRepository.saveAndFlush(new CustomerChain("Inactive Co", GSTIN_3, group));
        inactiveChain.deactivate();
        chainRepository.saveAndFlush(inactiveChain);

        Brand brand = brandRepository.saveAndFlush(new Brand("Alpha", chainA));
        brandRepository.saveAndFlush(new Brand("Beta", chainB));

        Integer originalId = brand.getBrandId();
        LocalDateTime originalCreatedAt = brand.getCreatedAt();
        LocalDateTime originalUpdatedAt = brand.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(put("/api/admin/brands/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"Alpha Renamed","chainId":%d}
                        """.formatted(chainB.getChainId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brandId").value(originalId))
                .andExpect(jsonPath("$.brandName").value("Alpha Renamed"))
                .andExpect(jsonPath("$.chainId").value(chainB.getChainId()))
                .andExpect(jsonPath("$.companyName").value("Company B"))
                .andExpect(jsonPath("$.active").value(true));

        Brand reloaded = brandRepository.findWithChainAndGroupByBrandId(originalId).orElseThrow();
        assertEquals(originalId, reloaded.getBrandId());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());
        assertTrue(reloaded.getUpdatedAt().isAfter(originalUpdatedAt));
        assertTrue(reloaded.isActive());

        // Renaming to duplicate inside Company B fails
        mockMvc.perform(put("/api/admin/brands/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"beta","chainId":%d}
                        """.formatted(chainB.getChainId())))
                .andExpect(status().isConflict());

        // Changing to inactive company fails
        mockMvc.perform(put("/api/admin/brands/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"Alpha Move","chainId":%d}
                        """.formatted(inactiveChain.getChainId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Only active companies can be selected when changing a brand's company."));
    }

    @Test
    void filterBrandsByCompanyByGroupAndCombined() throws Exception {
        String adminToken = tokenFor("bm-filter-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group A"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group B"));
        CustomerChain chainA1 = chainRepository.saveAndFlush(new CustomerChain("Co A1", GSTIN_1, groupA));
        CustomerChain chainA2 = chainRepository.saveAndFlush(new CustomerChain("Co A2", GSTIN_2, groupA));
        CustomerChain chainB1 = chainRepository.saveAndFlush(new CustomerChain("Co B1", GSTIN_3, groupB));

        brandRepository.saveAndFlush(new Brand("Brand A1", chainA1));
        brandRepository.saveAndFlush(new Brand("Brand A2", chainA2));
        brandRepository.saveAndFlush(new Brand("Brand B1", chainB1));

        // All
        mockMvc.perform(get("/api/admin/brands")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // By Company
        mockMvc.perform(get("/api/admin/brands")
                .param("chainId", String.valueOf(chainA1.getChainId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brandName").value("Brand A1"));

        // By Group
        mockMvc.perform(get("/api/admin/brands")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Combined matching
        mockMvc.perform(get("/api/admin/brands")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .param("chainId", String.valueOf(chainA2.getChainId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brandName").value("Brand A2"));

        // Combined non-matching (chainB1 does not belong to groupA)
        mockMvc.perform(get("/api/admin/brands")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .param("chainId", String.valueOf(chainB1.getChainId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deactivateAndActivateBrandSoftDeletesAndBlocksChainDeactivationAndDeleteMethod() throws Exception {
        String adminToken = tokenFor("bm-deact-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Parent Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Parent Company", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Core Brand", chain));
        Integer brandId = brand.getBrandId();
        LocalDateTime createdAt = brand.getCreatedAt();
        LocalDateTime initialUpdatedAt = brand.getUpdatedAt();

        // Assignment 3 protection: Chain cannot be deactivated while linked to a Brand
        mockMvc.perform(patch("/api/admin/chains/" + chain.getChainId() + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This company cannot be deactivated because it is associated with one or more brands."));

        Thread.sleep(25);

        // Soft deactivate brand
        mockMvc.perform(patch("/api/admin/brands/" + brandId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brandId").value(brandId))
                .andExpect(jsonPath("$.active").value(false));

        Brand inactive = brandRepository.findWithChainAndGroupByBrandId(brandId).orElseThrow();
        assertFalse(inactive.isActive());
        assertEquals(createdAt, inactive.getCreatedAt());
        assertTrue(inactive.getUpdatedAt().isAfter(initialUpdatedAt));
        assertNotEquals(0, brandRepository.count());

        // Deactivating again fails
        mockMvc.perform(patch("/api/admin/brands/" + brandId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This brand is already inactive."));

        LocalDateTime inactiveUpdatedAt = inactive.getUpdatedAt();
        Thread.sleep(25);

        // Activate brand
        mockMvc.perform(patch("/api/admin/brands/" + brandId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        Brand reactivated = brandRepository.findWithChainAndGroupByBrandId(brandId).orElseThrow();
        assertTrue(reactivated.isActive());
        assertEquals(createdAt, reactivated.getCreatedAt());
        assertTrue(reactivated.getUpdatedAt().isAfter(inactiveUpdatedAt));

        // Activating again fails
        mockMvc.perform(patch("/api/admin/brands/" + brandId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This brand is already active."));

        // Permanent delete returns 405
        mockMvc.perform(delete("/api/admin/brands/" + brandId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void brandEndpointsRequireAdminRoleAndHandleInvalidIds() throws Exception {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Sec Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Sec Co", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Sec Brand", chain));
        String salesToken = tokenFor("bm-sales@example.com", Role.SALES_PERSON);
        String adminToken = tokenFor("bm-sec-admin@example.com", Role.ADMIN);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/admin/brands")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/brands/summary")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/brands")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"X","chainId":%d}
                        """.formatted(chain.getChainId())))
                .andExpect(status().isUnauthorized());

        // SALES_PERSON -> 403
        mockMvc.perform(get("/api/admin/brands")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/brands/summary")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/brands/companies")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/brands/groups")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/brands/" + brand.getBrandId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/brands")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"Sales Brand","chainId":%d}
                        """.formatted(chain.getChainId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/brands/" + brand.getBrandId())
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"brandName":"Sales Edit","chainId":%d}
                        """.formatted(chain.getChainId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/brands/" + brand.getBrandId() + "/deactivate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/brands/" + brand.getBrandId() + "/activate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());

        // Invalid / missing IDs for ADMIN
        mockMvc.perform(get("/api/admin/brands/not-a-number")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/admin/brands/99999")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Brand was not found."));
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
