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
import com.codeb.mis.zone.Zone;
import com.codeb.mis.zone.ZoneRepository;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:zone_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class ZoneManagementTests {

    private static final String GSTIN_1 = "27AABCU9603R1ZM";
    private static final String GSTIN_2 = "29ABCDE1234F1Z5";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerGroupRepository groupRepository;

    @Autowired
    private CustomerChainRepository chainRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @Test
    void createListGetByIdAndSummaryReturnHierarchyCounts() throws Exception {
        String adminToken = tokenFor("zm-create-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Hospitality Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Acme Hospitality", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Acme Cafe", chain));

        String responseBody = mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"  West Zone  ","brandId":%d}
                        """.formatted(brand.getBrandId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.zoneId").isNumber())
                .andExpect(jsonPath("$.zoneName").value("West Zone"))
                .andExpect(jsonPath("$.brandId").value(brand.getBrandId()))
                .andExpect(jsonPath("$.brandName").value("Acme Cafe"))
                .andExpect(jsonPath("$.chainId").value(chain.getChainId()))
                .andExpect(jsonPath("$.companyName").value("Acme Hospitality"))
                .andExpect(jsonPath("$.groupId").value(group.getGroupId()))
                .andExpect(jsonPath("$.groupName").value("Hospitality Group"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(responseBody.contains("West Zone"));

        Zone saved = zoneRepository.findFiltered(null, null, null).get(0);

        mockMvc.perform(get("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].zoneName").value("West Zone"));

        mockMvc.perform(get("/api/admin/zones/" + saved.getZoneId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zoneId").value(saved.getZoneId()))
                .andExpect(jsonPath("$.brandName").value("Acme Cafe"))
                .andExpect(jsonPath("$.companyName").value("Acme Hospitality"))
                .andExpect(jsonPath("$.groupName").value("Hospitality Group"));

        mockMvc.perform(get("/api/admin/zones/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGroups").value(1))
                .andExpect(jsonPath("$.totalChains").value(1))
                .andExpect(jsonPath("$.totalBrands").value(1))
                .andExpect(jsonPath("$.totalZones").value(1));

        mockMvc.perform(get("/api/admin/zones/brands")
                .param("activeOnly", "true")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/admin/zones/chains")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/admin/zones/groups")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void validationEnforcesBlankLengthDuplicatePerBrandSameNameAcrossBrandsAndBrandState() throws Exception {
        String adminToken = tokenFor("zm-val-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Retail Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Retail Co", GSTIN_1, group));
        Brand activeBrandA = brandRepository.saveAndFlush(new Brand("Brand A", chain));
        Brand activeBrandB = brandRepository.saveAndFlush(new Brand("Brand B", chain));
        Brand inactiveBrand = brandRepository.saveAndFlush(new Brand("Inactive Brand", chain));
        inactiveBrand.deactivate();
        brandRepository.saveAndFlush(inactiveBrand);

        Zone existing = zoneRepository.saveAndFlush(new Zone("North Zone", activeBrandA));
        Zone inactiveZone = zoneRepository.saveAndFlush(new Zone("Legacy Zone", activeBrandA));
        inactiveZone.deactivate();
        zoneRepository.saveAndFlush(inactiveZone);

        // Empty / blank zone name & missing brand
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"   ","brandId":null}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.zoneName").exists())
                .andExpect(jsonPath("$.fieldErrors.brandId").exists());

        // Exceeds 50 characters
        String tooLong = "Z".repeat(51);
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"%s","brandId":%d}
                        """.formatted(tooLong, activeBrandA.getBrandId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Zone name must not exceed 50 characters."));

        // Duplicate under same brand (case-insensitive)
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"north zone","brandId":%d}
                        """.formatted(activeBrandA.getBrandId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Zone already exists for the selected brand."));

        // Duplicate of inactive zone under same brand
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"LEGACY ZONE","brandId":%d}
                        """.formatted(activeBrandA.getBrandId())))
                .andExpect(status().isConflict());

        // Same zone name under a DIFFERENT brand is allowed
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"North Zone","brandId":%d}
                        """.formatted(activeBrandB.getBrandId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brandId").value(activeBrandB.getBrandId()));

        // Invalid (non-existing) brand ID rejected
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"East Zone","brandId":99999}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected brand was not found."));

        // Inactive brand rejected
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"East Zone","brandId":%d}
                        """.formatted(inactiveBrand.getBrandId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only active brands can be selected when adding a zone."));

        // DB unique constraint
        assertThrows(
                DataIntegrityViolationException.class,
                () -> zoneRepository.saveAndFlush(new Zone(existing.getZoneName(), activeBrandA)));
    }

    @Test
    void updateZoneChangesNameAndBrandPreservesIdCreatedAtAndStatus() throws Exception {
        String adminToken = tokenFor("zm-upd-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Group One"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Company A", GSTIN_1, group));
        Brand brandA = brandRepository.saveAndFlush(new Brand("Brand A", chain));
        Brand brandB = brandRepository.saveAndFlush(new Brand("Brand B", chain));
        Brand inactiveBrand = brandRepository.saveAndFlush(new Brand("Old Brand", chain));
        inactiveBrand.deactivate();
        brandRepository.saveAndFlush(inactiveBrand);

        Zone zone = zoneRepository.saveAndFlush(new Zone("South Zone", brandA));
        zoneRepository.saveAndFlush(new Zone("Central Zone", brandB));

        Integer originalId = zone.getZoneId();
        LocalDateTime originalCreatedAt = zone.getCreatedAt();
        LocalDateTime originalUpdatedAt = zone.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(put("/api/admin/zones/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"South Zone Updated","brandId":%d}
                        """.formatted(brandB.getBrandId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zoneId").value(originalId))
                .andExpect(jsonPath("$.zoneName").value("South Zone Updated"))
                .andExpect(jsonPath("$.brandId").value(brandB.getBrandId()))
                .andExpect(jsonPath("$.active").value(true));

        Zone reloaded = zoneRepository.findWithHierarchyByZoneId(originalId).orElseThrow();
        assertEquals(originalId, reloaded.getZoneId());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());
        assertTrue(reloaded.getUpdatedAt().isAfter(originalUpdatedAt));
        assertTrue(reloaded.isActive());

        // Duplicate under target brand fails
        mockMvc.perform(put("/api/admin/zones/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"central zone","brandId":%d}
                        """.formatted(brandB.getBrandId())))
                .andExpect(status().isConflict());

        // Changing to inactive brand fails
        mockMvc.perform(put("/api/admin/zones/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"Moved Zone","brandId":%d}
                        """.formatted(inactiveBrand.getBrandId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only active brands can be selected when changing a zone's brand."));

        // Editing an inactive zone does NOT reset active to true
        zone.deactivate();
        zoneRepository.saveAndFlush(zone);
        mockMvc.perform(put("/api/admin/zones/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"Still Inactive","brandId":%d}
                        """.formatted(brandB.getBrandId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deactivateAndActivateZoneAndBrandDeactivationProtection() throws Exception {
        String adminToken = tokenFor("zm-deact-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Parent Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Parent Company", GSTIN_1, group));
        Brand linkedBrand = brandRepository.saveAndFlush(new Brand("Linked Brand", chain));
        Brand unlinkedBrand = brandRepository.saveAndFlush(new Brand("Unlinked Brand", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("Core Zone", linkedBrand));
        Integer zoneId = zone.getZoneId();
        LocalDateTime createdAt = zone.getCreatedAt();
        LocalDateTime initialUpdatedAt = zone.getUpdatedAt();

        // Brand WITH associated zones CANNOT be deactivated
        mockMvc.perform(patch("/api/admin/brands/" + linkedBrand.getBrandId() + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "This brand cannot be deactivated because it is associated with one or more zones."));
        assertTrue(brandRepository.findById(linkedBrand.getBrandId()).orElseThrow().isActive());

        // Brand WITHOUT associated zones CAN be deactivated
        mockMvc.perform(patch("/api/admin/brands/" + unlinkedBrand.getBrandId() + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        Thread.sleep(25);

        // Soft deactivate zone
        mockMvc.perform(patch("/api/admin/zones/" + zoneId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zoneId").value(zoneId))
                .andExpect(jsonPath("$.active").value(false));

        Zone inactive = zoneRepository.findWithHierarchyByZoneId(zoneId).orElseThrow();
        assertFalse(inactive.isActive());
        assertEquals(createdAt, inactive.getCreatedAt());
        assertTrue(inactive.getUpdatedAt().isAfter(initialUpdatedAt));
        assertNotEquals(0, zoneRepository.count());

        // Deactivating again returns 400
        mockMvc.perform(patch("/api/admin/zones/" + zoneId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This zone is already inactive."));

        LocalDateTime inactiveUpdatedAt = inactive.getUpdatedAt();
        Thread.sleep(25);

        // Activate zone
        mockMvc.perform(patch("/api/admin/zones/" + zoneId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        Zone reactivated = zoneRepository.findWithHierarchyByZoneId(zoneId).orElseThrow();
        assertTrue(reactivated.isActive());
        assertEquals(createdAt, reactivated.getCreatedAt());
        assertTrue(reactivated.getUpdatedAt().isAfter(inactiveUpdatedAt));

        // Activating again returns 400
        mockMvc.perform(patch("/api/admin/zones/" + zoneId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This zone is already active."));

        // Physical DELETE returns 405
        mockMvc.perform(delete("/api/admin/zones/" + zoneId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void filterZonesByGroupChainBrandAndCombined() throws Exception {
        String adminToken = tokenFor("zm-filter-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group A"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group B"));
        CustomerChain chainA = chainRepository.saveAndFlush(new CustomerChain("Chain A", GSTIN_1, groupA));
        CustomerChain chainB = chainRepository.saveAndFlush(new CustomerChain("Chain B", GSTIN_2, groupB));
        Brand brandA1 = brandRepository.saveAndFlush(new Brand("Brand A1", chainA));
        Brand brandA2 = brandRepository.saveAndFlush(new Brand("Brand A2", chainA));
        Brand brandB1 = brandRepository.saveAndFlush(new Brand("Brand B1", chainB));

        zoneRepository.saveAndFlush(new Zone("Zone A1", brandA1));
        zoneRepository.saveAndFlush(new Zone("Zone A2", brandA2));
        zoneRepository.saveAndFlush(new Zone("Zone B1", brandB1));

        // By Group
        mockMvc.perform(get("/api/admin/zones")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // By Chain
        mockMvc.perform(get("/api/admin/zones")
                .param("chainId", String.valueOf(chainB.getChainId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].zoneName").value("Zone B1"));

        // By Brand
        mockMvc.perform(get("/api/admin/zones")
                .param("brandId", String.valueOf(brandA1.getBrandId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].zoneName").value("Zone A1"));

        // Combined matching
        mockMvc.perform(get("/api/admin/zones")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .param("chainId", String.valueOf(chainA.getChainId()))
                .param("brandId", String.valueOf(brandA2.getBrandId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].zoneName").value("Zone A2"));

        // Combined non-matching
        mockMvc.perform(get("/api/admin/zones")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .param("brandId", String.valueOf(brandB1.getBrandId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void zoneEndpointsRequireAdminRoleAndRejectInvalidIds() throws Exception {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Sec Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Sec Co", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Sec Brand", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("Sec Zone", brand));
        String salesToken = tokenFor("zm-sales@example.com", Role.SALES_PERSON);
        String adminToken = tokenFor("zm-sec-admin@example.com", Role.ADMIN);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/admin/zones")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/zones/summary")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/zones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"X","brandId":%d}
                        """.formatted(brand.getBrandId())))
                .andExpect(status().isUnauthorized());

        // SALES_PERSON -> 403
        mockMvc.perform(get("/api/admin/zones")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/zones/summary")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/zones/brands")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/zones/chains")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/zones/groups")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/zones/" + zone.getZoneId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/zones")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"Sales Zone","brandId":%d}
                        """.formatted(brand.getBrandId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/zones/" + zone.getZoneId())
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"zoneName":"Sales Edit","brandId":%d}
                        """.formatted(brand.getBrandId())))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/zones/" + zone.getZoneId() + "/deactivate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/zones/" + zone.getZoneId() + "/activate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());

        // Invalid / missing IDs for ADMIN
        mockMvc.perform(get("/api/admin/zones/not-a-number")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/admin/zones/99999")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Zone was not found."));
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
