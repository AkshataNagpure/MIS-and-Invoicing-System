package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
import com.codeb.mis.estimate.Estimate;
import com.codeb.mis.estimate.EstimateRepository;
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
        "spring.datasource.url=jdbc:h2:mem:estimate_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class EstimateManagementTests {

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
    private EstimateRepository estimateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @Test
    void createListGetByIdSummaryAndOptionsCalculateTotalOnBackend() throws Exception {
        String adminToken = tokenFor("est-create-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Hospitality Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Acme Hospitality", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Acme Cafe", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("West Zone", brand));

        // Intentionally pass a tampered totalCost=1 to confirm backend calculates authoritatively
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "  Catering Setup  ",
                          "qty": 10,
                          "costPerUnit": 500.25,
                          "totalCost": 1,
                          "deliveryDate": "2027-01-15",
                          "deliveryDetails": "  Morning delivery  "
                        }
                        """.formatted(
                        group.getGroupId(), chain.getChainId(), brand.getBrandId(), zone.getZoneId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estimatedId").isNumber())
                .andExpect(jsonPath("$.groupId").value(group.getGroupId()))
                .andExpect(jsonPath("$.groupName").value("Hospitality Group"))
                .andExpect(jsonPath("$.chainId").value(chain.getChainId()))
                .andExpect(jsonPath("$.companyName").value("Acme Hospitality"))
                .andExpect(jsonPath("$.brandId").value(brand.getBrandId()))
                .andExpect(jsonPath("$.brandName").value("Acme Cafe"))
                .andExpect(jsonPath("$.zoneId").value(zone.getZoneId()))
                .andExpect(jsonPath("$.zoneName").value("West Zone"))
                .andExpect(jsonPath("$.service").value("Catering Setup"))
                .andExpect(jsonPath("$.qty").value(10))
                .andExpect(jsonPath("$.costPerUnit").value(500.25))
                .andExpect(jsonPath("$.totalCost").value(5002.50))
                .andExpect(jsonPath("$.deliveryDate").value("2027-01-15"))
                .andExpect(jsonPath("$.deliveryDetails").value("Morning delivery"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        Estimate saved = estimateRepository.findFiltered(null, null, null).get(0);
        assertEquals(new BigDecimal("5002.50"), saved.getTotalCost());

        mockMvc.perform(get("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].estimatedId").value(saved.getEstimatedId()));

        mockMvc.perform(get("/api/admin/estimates/" + saved.getEstimatedId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedId").value(saved.getEstimatedId()))
                .andExpect(jsonPath("$.brandId").value(brand.getBrandId()))
                .andExpect(jsonPath("$.zoneId").value(zone.getZoneId()));

        mockMvc.perform(get("/api/admin/estimates/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEstimates").value(1))
                .andExpect(jsonPath("$.activeEstimates").value(1))
                .andExpect(jsonPath("$.inactiveEstimates").value(0));

        mockMvc.perform(get("/api/admin/estimates/groups").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/estimates/chains").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/estimates/brands").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/estimates/zones").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void validationRejectsInvalidFieldsHierarchyMismatchDuplicatesAndLongGroupName() throws Exception {
        String adminToken = tokenFor("est-val-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group A"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group B"));
        CustomerGroup longGroup = groupRepository.saveAndFlush(new CustomerGroup("G".repeat(51)));
        CustomerChain chainA = chainRepository.saveAndFlush(new CustomerChain("Chain A", GSTIN_1, groupA));
        CustomerChain chainB = chainRepository.saveAndFlush(new CustomerChain("Chain B", GSTIN_2, groupB));
        CustomerChain longChain = chainRepository.saveAndFlush(new CustomerChain("Long Chain", "24ABCDE1234F1Z2", longGroup));
        Brand brandA = brandRepository.saveAndFlush(new Brand("Brand A", chainA));
        Brand brandB = brandRepository.saveAndFlush(new Brand("Brand B", chainB));
        Brand longBrand = brandRepository.saveAndFlush(new Brand("Long Brand", longChain));
        Zone zoneA = zoneRepository.saveAndFlush(new Zone("Zone A", brandA));
        Zone zoneB = zoneRepository.saveAndFlush(new Zone("Zone B", brandB));
        Zone longZone = zoneRepository.saveAndFlush(new Zone("Long Zone", longBrand));

        // Blank service, zero qty, negative cost, missing date
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "   ",
                          "qty": 0,
                          "costPerUnit": -10,
                          "deliveryDate": null
                        }
                        """.formatted(
                        groupA.getGroupId(), chainA.getChainId(), brandA.getBrandId(), zoneA.getZoneId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.service").exists())
                .andExpect(jsonPath("$.fieldErrors.qty").exists())
                .andExpect(jsonPath("$.fieldErrors.costPerUnit").exists())
                .andExpect(jsonPath("$.fieldErrors.deliveryDate").exists());

        // Length overflow on service and deliveryDetails
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "%s",
                          "qty": 1,
                          "costPerUnit": 100,
                          "deliveryDate": "2027-01-15",
                          "deliveryDetails": "%s"
                        }
                        """.formatted(
                        groupA.getGroupId(),
                        chainA.getChainId(),
                        brandA.getBrandId(),
                        zoneA.getZoneId(),
                        "S".repeat(101),
                        "D".repeat(501))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.service").exists())
                .andExpect(jsonPath("$.fieldErrors.deliveryDetails").exists());

        // Group name > 50 chars returns clean 400 rather than 503 truncation
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Banner Print",
                          "qty": 2,
                          "costPerUnit": 100,
                          "deliveryDate": "2027-01-15"
                        }
                        """.formatted(
                        longGroup.getGroupId(),
                        longChain.getChainId(),
                        longBrand.getBrandId(),
                        longZone.getZoneId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Selected group name exceeds 50 characters and cannot be stored on an estimate."));

        // Chain does not belong to group
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Banner Print",
                          "qty": 2,
                          "costPerUnit": 100,
                          "deliveryDate": "2027-01-15"
                        }
                        """.formatted(
                        groupA.getGroupId(), chainB.getChainId(), brandB.getBrandId(), zoneB.getZoneId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected chain does not belong to the selected group."));

        // Brand does not belong to chain
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Banner Print",
                          "qty": 2,
                          "costPerUnit": 100,
                          "deliveryDate": "2027-01-15"
                        }
                        """.formatted(
                        groupA.getGroupId(), chainA.getChainId(), brandB.getBrandId(), zoneB.getZoneId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected brand does not belong to the selected chain."));

        // Zone does not belong to brand
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Banner Print",
                          "qty": 2,
                          "costPerUnit": 100,
                          "deliveryDate": "2027-01-15"
                        }
                        """.formatted(
                        groupA.getGroupId(), chainA.getChainId(), brandA.getBrandId(), zoneB.getZoneId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected zone does not belong to the selected brand."));

        // Duplicate rejected even if existing estimate is INACTIVE
        Estimate inactive = new Estimate(
                chainA,
                groupA.getGroupName(),
                brandA.getBrandName(),
                zoneA.getZoneName(),
                "Menu Print",
                5,
                new BigDecimal("200.00"),
                LocalDate.of(2027, 2, 1),
                null);
        inactive.deactivate();
        estimateRepository.saveAndFlush(inactive);

        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "menu print",
                          "qty": 8,
                          "costPerUnit": 250,
                          "deliveryDate": "2027-02-01"
                        }
                        """.formatted(
                        groupA.getGroupId(), chainA.getChainId(), brandA.getBrandId(), zoneA.getZoneId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "An estimate with the same chain, brand, zone, service, and delivery date already exists."));
    }

    @Test
    void updatePreservesIdCreatedAtAndStatusAndRecalculatesTotal() throws Exception {
        String adminToken = tokenFor("est-upd-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Group One"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Company A", GSTIN_1, group));
        Brand brandA = brandRepository.saveAndFlush(new Brand("Brand A", chain));
        Brand brandB = brandRepository.saveAndFlush(new Brand("Brand B", chain));
        Zone zoneA = zoneRepository.saveAndFlush(new Zone("Zone A", brandA));
        Zone zoneB = zoneRepository.saveAndFlush(new Zone("Zone B", brandB));

        Estimate estimate = estimateRepository.saveAndFlush(new Estimate(
                chain,
                group.getGroupName(),
                brandA.getBrandName(),
                zoneA.getZoneName(),
                "Initial Service",
                4,
                new BigDecimal("100.00"),
                LocalDate.of(2027, 3, 10),
                "Initial details"));
        Integer originalId = estimate.getEstimatedId();
        LocalDateTime originalCreatedAt = estimate.getCreatedAt();
        LocalDateTime originalUpdatedAt = estimate.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(put("/api/admin/estimates/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Updated Service",
                          "qty": 10,
                          "costPerUnit": 500,
                          "deliveryDate": "2027-03-20",
                          "deliveryDetails": "Updated instructions"
                        }
                        """.formatted(
                        group.getGroupId(), chain.getChainId(), brandB.getBrandId(), zoneB.getZoneId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedId").value(originalId))
                .andExpect(jsonPath("$.brandName").value("Brand B"))
                .andExpect(jsonPath("$.zoneName").value("Zone B"))
                .andExpect(jsonPath("$.service").value("Updated Service"))
                .andExpect(jsonPath("$.totalCost").value(5000.00))
                .andExpect(jsonPath("$.active").value(true));

        Estimate reloaded = estimateRepository.findWithChainAndGroupByEstimatedId(originalId).orElseThrow();
        assertEquals(originalId, reloaded.getEstimatedId());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());
        assertTrue(reloaded.getUpdatedAt().isAfter(originalUpdatedAt));
        assertTrue(reloaded.isActive());

        // Editing an inactive estimate preserves inactive status and allows retaining inactive parent
        zoneB.deactivate();
        zoneRepository.saveAndFlush(zoneB);
        reloaded.deactivate();
        estimateRepository.saveAndFlush(reloaded);

        mockMvc.perform(put("/api/admin/estimates/" + originalId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "groupId": %d,
                          "chainId": %d,
                          "brandId": %d,
                          "zoneId": %d,
                          "service": "Still Inactive Service",
                          "qty": 2,
                          "costPerUnit": 150,
                          "deliveryDate": "2027-03-20"
                        }
                        """.formatted(
                        group.getGroupId(), chain.getChainId(), brandB.getBrandId(), zoneB.getZoneId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedId").value(originalId))
                .andExpect(jsonPath("$.totalCost").value(300.00))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deactivateAndActivateSoftToggleRejectsRepeatsAndDisallowsDelete() throws Exception {
        String adminToken = tokenFor("est-toggle-admin@example.com", Role.ADMIN);
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Toggle Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Toggle Co", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Toggle Brand", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("Toggle Zone", brand));

        Estimate estimate = estimateRepository.saveAndFlush(new Estimate(
                chain,
                group.getGroupName(),
                brand.getBrandName(),
                zone.getZoneName(),
                "Event Setup",
                3,
                new BigDecimal("1000.00"),
                LocalDate.of(2027, 4, 5),
                null));
        Integer estimatedId = estimate.getEstimatedId();
        LocalDateTime createdAt = estimate.getCreatedAt();
        LocalDateTime initialUpdatedAt = estimate.getUpdatedAt();

        Thread.sleep(25);

        mockMvc.perform(patch("/api/admin/estimates/" + estimatedId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedId").value(estimatedId))
                .andExpect(jsonPath("$.active").value(false));

        Estimate inactive = estimateRepository.findWithChainAndGroupByEstimatedId(estimatedId).orElseThrow();
        assertFalse(inactive.isActive());
        assertEquals(createdAt, inactive.getCreatedAt());
        assertTrue(inactive.getUpdatedAt().isAfter(initialUpdatedAt));
        assertNotEquals(0, estimateRepository.count());

        mockMvc.perform(get("/api/admin/estimates/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEstimates").value(1))
                .andExpect(jsonPath("$.activeEstimates").value(0))
                .andExpect(jsonPath("$.inactiveEstimates").value(1));

        mockMvc.perform(patch("/api/admin/estimates/" + estimatedId + "/deactivate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This estimate is already inactive."));

        LocalDateTime inactiveUpdatedAt = inactive.getUpdatedAt();
        Thread.sleep(25);

        mockMvc.perform(patch("/api/admin/estimates/" + estimatedId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedId").value(estimatedId))
                .andExpect(jsonPath("$.active").value(true));

        Estimate reactivated = estimateRepository.findWithChainAndGroupByEstimatedId(estimatedId).orElseThrow();
        assertTrue(reactivated.isActive());
        assertEquals(createdAt, reactivated.getCreatedAt());
        assertTrue(reactivated.getUpdatedAt().isAfter(inactiveUpdatedAt));
        assertEquals(1, estimateRepository.count());

        mockMvc.perform(patch("/api/admin/estimates/" + estimatedId + "/activate")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This estimate is already active."));

        mockMvc.perform(delete("/api/admin/estimates/" + estimatedId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void filtersEstimatesByGroupBrandStatusAndRejectsInvalidStatus() throws Exception {
        String adminToken = tokenFor("est-filter-admin@example.com", Role.ADMIN);
        CustomerGroup groupA = groupRepository.saveAndFlush(new CustomerGroup("Group A"));
        CustomerGroup groupB = groupRepository.saveAndFlush(new CustomerGroup("Group B"));
        CustomerChain chainA = chainRepository.saveAndFlush(new CustomerChain("Chain A", GSTIN_1, groupA));
        CustomerChain chainB = chainRepository.saveAndFlush(new CustomerChain("Chain B", GSTIN_2, groupB));
        Brand brandA = brandRepository.saveAndFlush(new Brand("Alpha Brand", chainA));
        Brand brandB = brandRepository.saveAndFlush(new Brand("Beta Brand", chainB));
        Zone zoneA = zoneRepository.saveAndFlush(new Zone("Zone A", brandA));
        Zone zoneB = zoneRepository.saveAndFlush(new Zone("Zone B", brandB));

        estimateRepository.saveAndFlush(new Estimate(
                chainA, groupA.getGroupName(), brandA.getBrandName(), zoneA.getZoneName(),
                "Active A", 1, new BigDecimal("100.00"), LocalDate.of(2027, 5, 1), null));
        Estimate inactiveB = new Estimate(
                chainB, groupB.getGroupName(), brandB.getBrandName(), zoneB.getZoneName(),
                "Inactive B", 2, new BigDecimal("200.00"), LocalDate.of(2027, 5, 2), null);
        inactiveB.deactivate();
        estimateRepository.saveAndFlush(inactiveB);

        mockMvc.perform(get("/api/admin/estimates")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].service").value("Active A"));

        mockMvc.perform(get("/api/admin/estimates")
                .param("brandName", "beta brand")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].service").value("Inactive B"));

        mockMvc.perform(get("/api/admin/estimates")
                .param("status", "INACTIVE")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].service").value("Inactive B"));

        mockMvc.perform(get("/api/admin/estimates")
                .param("status", "ACTIVE")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].service").value("Active A"));

        mockMvc.perform(get("/api/admin/estimates")
                .param("groupId", String.valueOf(groupA.getGroupId()))
                .param("status", "INACTIVE")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/admin/estimates")
                .param("status", "INVALID")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid status filter. Use ALL, ACTIVE, or INACTIVE."));
    }

    @Test
    void estimateEndpointsRequireAdminRoleAndRejectInvalidIds() throws Exception {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup("Sec Group"));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain("Sec Co", GSTIN_1, group));
        Brand brand = brandRepository.saveAndFlush(new Brand("Sec Brand", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("Sec Zone", brand));
        Estimate estimate = estimateRepository.saveAndFlush(new Estimate(
                chain, group.getGroupName(), brand.getBrandName(), zone.getZoneName(),
                "Sec Service", 1, new BigDecimal("50.00"), LocalDate.of(2027, 6, 1), null));
        String salesToken = tokenFor("est-sales@example.com", Role.SALES_PERSON);
        String adminToken = tokenFor("est-sec-admin@example.com", Role.ADMIN);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/admin/estimates")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/estimates/summary")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/estimates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());

        // SALES_PERSON -> 403
        mockMvc.perform(get("/api/admin/estimates").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/summary").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/groups").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/chains").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/brands").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/zones").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/estimates/" + estimate.getEstimatedId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/estimates")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/estimates/" + estimate.getEstimatedId())
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/estimates/" + estimate.getEstimatedId() + "/deactivate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/estimates/" + estimate.getEstimatedId() + "/activate")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());

        // Invalid / missing IDs for ADMIN
        mockMvc.perform(get("/api/admin/estimates/not-a-number")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/admin/estimates/99999")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Estimate was not found."));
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
