package com.codeb.mis.estimate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.brand.Brand;
import com.codeb.mis.brand.BrandCompanyOptionResponse;
import com.codeb.mis.brand.BrandRepository;
import com.codeb.mis.chain.ChainGroupOptionResponse;
import com.codeb.mis.chain.CustomerChain;
import com.codeb.mis.chain.CustomerChainRepository;
import com.codeb.mis.group.CustomerGroup;
import com.codeb.mis.group.CustomerGroupRepository;
import com.codeb.mis.zone.Zone;
import com.codeb.mis.zone.ZoneBrandOptionResponse;
import com.codeb.mis.zone.ZoneRepository;

@Service
public class EstimateService {

    private final EstimateRepository estimateRepository;
    private final CustomerGroupRepository groupRepository;
    private final CustomerChainRepository chainRepository;
    private final BrandRepository brandRepository;
    private final ZoneRepository zoneRepository;

    public EstimateService(
            EstimateRepository estimateRepository,
            CustomerGroupRepository groupRepository,
            CustomerChainRepository chainRepository,
            BrandRepository brandRepository,
            ZoneRepository zoneRepository) {
        this.estimateRepository = estimateRepository;
        this.groupRepository = groupRepository;
        this.chainRepository = chainRepository;
        this.brandRepository = brandRepository;
        this.zoneRepository = zoneRepository;
    }

    @Transactional(readOnly = true)
    public List<EstimateResponse> listEstimates(Integer groupId, String brandName, String status) {
        String trimmedBrand = (brandName == null || brandName.trim().isEmpty()) ? null : brandName.trim();
        Boolean activeFilter = parseStatusFilter(status);
        return estimateRepository.findFiltered(groupId, trimmedBrand, activeFilter).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstimateSummaryResponse getSummary() {
        long activeCount = estimateRepository.countByActiveTrue();
        long inactiveCount = estimateRepository.countByActiveFalse();
        return new EstimateSummaryResponse(activeCount + inactiveCount, activeCount, inactiveCount);
    }

    @Transactional(readOnly = true)
    public EstimateResponse getEstimate(Integer estimatedId) {
        return toResponse(findEstimate(estimatedId));
    }

    @Transactional(readOnly = true)
    public List<ChainGroupOptionResponse> listGroupOptions(boolean activeOnly) {
        return groupRepository.findAllByOrderByActiveDescGroupNameAsc().stream()
                .filter(group -> !activeOnly || group.isActive())
                .map(ChainGroupOptionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BrandCompanyOptionResponse> listChainOptions(boolean activeOnly) {
        return chainRepository.findAllByOrderByActiveDescCompanyNameAsc().stream()
                .filter(chain -> !activeOnly || chain.isActive())
                .map(BrandCompanyOptionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ZoneBrandOptionResponse> listBrandOptions(boolean activeOnly) {
        return brandRepository.findAllByOrderByActiveDescBrandNameAsc().stream()
                .filter(brand -> !activeOnly || brand.isActive())
                .map(ZoneBrandOptionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EstimateZoneOptionResponse> listZoneOptions(boolean activeOnly) {
        return zoneRepository.findFiltered(null, null, null).stream()
                .filter(zone -> !activeOnly || zone.isActive())
                .map(EstimateZoneOptionResponse::from)
                .toList();
    }

    @Transactional
    public EstimateResponse createEstimate(EstimateRequest request) {
        HierarchySelection selection = resolveAndValidateHierarchy(request, null);
        ValidatedFields fields = validateFields(request, selection);
        validateNoDuplicate(
                selection.chain().getChainId(),
                selection.brand().getBrandName(),
                selection.zone().getZoneName(),
                fields.service(),
                request.deliveryDate(),
                null);

        Estimate estimate = new Estimate(
                selection.chain(),
                selection.group().getGroupName(),
                selection.brand().getBrandName(),
                selection.zone().getZoneName(),
                fields.service(),
                request.qty(),
                fields.costPerUnit(),
                request.deliveryDate(),
                fields.deliveryDetails());

        Estimate saved = estimateRepository.saveAndFlush(estimate);
        return EstimateResponse.from(
                saved,
                selection.brand().getBrandId(),
                selection.zone().getZoneId());
    }

    @Transactional
    public EstimateResponse updateEstimate(Integer estimatedId, EstimateRequest request) {
        Estimate estimate = findEstimate(estimatedId);
        HierarchySelection selection = resolveAndValidateHierarchy(request, estimate);
        ValidatedFields fields = validateFields(request, selection);
        validateNoDuplicate(
                selection.chain().getChainId(),
                selection.brand().getBrandName(),
                selection.zone().getZoneName(),
                fields.service(),
                request.deliveryDate(),
                estimatedId);

        estimate.updateDetails(
                selection.chain(),
                selection.group().getGroupName(),
                selection.brand().getBrandName(),
                selection.zone().getZoneName(),
                fields.service(),
                request.qty(),
                fields.costPerUnit(),
                request.deliveryDate(),
                fields.deliveryDetails());

        Estimate saved = estimateRepository.saveAndFlush(estimate);
        return EstimateResponse.from(
                saved,
                selection.brand().getBrandId(),
                selection.zone().getZoneId());
    }

    @Transactional
    public EstimateResponse deactivateEstimate(Integer estimatedId) {
        Estimate estimate = findEstimate(estimatedId);
        if (!estimate.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This estimate is already inactive.");
        }
        estimate.deactivate();
        return toResponse(estimateRepository.saveAndFlush(estimate));
    }

    @Transactional
    public EstimateResponse activateEstimate(Integer estimatedId) {
        Estimate estimate = findEstimate(estimatedId);
        if (estimate.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This estimate is already active.");
        }
        estimate.activate();
        return toResponse(estimateRepository.saveAndFlush(estimate));
    }

    private Estimate findEstimate(Integer estimatedId) {
        return estimateRepository.findWithChainAndGroupByEstimatedId(estimatedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estimate was not found."));
    }

    private HierarchySelection resolveAndValidateHierarchy(EstimateRequest request, Estimate existing) {
        CustomerGroup group = groupRepository.findById(request.groupId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected group was not found."));
        CustomerChain chain = chainRepository.findWithGroupByChainId(request.chainId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected chain was not found."));
        Brand brand = brandRepository.findWithChainAndGroupByBrandId(request.brandId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected brand was not found."));
        Zone zone = zoneRepository.findWithHierarchyByZoneId(request.zoneId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected zone was not found."));

        if (!chain.getGroup().getGroupId().equals(group.getGroupId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected chain does not belong to the selected group.");
        }
        if (!brand.getChain().getChainId().equals(chain.getChainId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected brand does not belong to the selected chain.");
        }
        if (!zone.getBrand().getBrandId().equals(brand.getBrandId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected zone does not belong to the selected brand.");
        }

        boolean sameGroup = existing != null
                && existing.getChain().getGroup().getGroupId().equals(group.getGroupId());
        boolean sameChain = existing != null
                && existing.getChain().getChainId().equals(chain.getChainId());
        boolean sameBrand = sameChain
                && existing.getBrandName().equalsIgnoreCase(brand.getBrandName());
        boolean sameZone = sameBrand
                && existing.getZoneName().equalsIgnoreCase(zone.getZoneName());

        if (!sameGroup && !group.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only active groups can be selected for an estimate.");
        }
        if (!sameChain && !chain.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only active chains can be selected for an estimate.");
        }
        if (!sameBrand && !brand.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only active brands can be selected for an estimate.");
        }
        if (!sameZone && !zone.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only active zones can be selected for an estimate.");
        }

        return new HierarchySelection(group, chain, brand, zone);
    }

    private ValidatedFields validateFields(EstimateRequest request, HierarchySelection selection) {
        if (selection.group().getGroupName().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected group name exceeds 50 characters and cannot be stored on an estimate.");
        }
        if (selection.brand().getBrandName().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected brand name must not exceed 50 characters.");
        }
        if (selection.zone().getZoneName().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected zone name must not exceed 50 characters.");
        }

        String service = request.service() == null ? "" : request.service().trim();
        if (service.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service provided is required.");
        }
        if (service.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Service provided must not exceed 100 characters.");
        }
        if (request.qty() == null || request.qty() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Total quantity must be at least 1.");
        }
        if (request.costPerUnit() == null || request.costPerUnit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cost per quantity must be greater than zero.");
        }
        BigDecimal costPerUnit = request.costPerUnit().setScale(2, RoundingMode.HALF_UP);
        try {
            Estimate.calculateTotalCost(request.qty(), costPerUnit);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        if (request.deliveryDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Expected delivery date is required.");
        }
        String deliveryDetails = request.deliveryDetails();
        if (deliveryDetails != null) {
            deliveryDetails = deliveryDetails.trim();
            if (deliveryDetails.isEmpty()) {
                deliveryDetails = null;
            } else if (deliveryDetails.length() > 500) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Other delivery details must not exceed 500 characters.");
            }
        }

        return new ValidatedFields(service, costPerUnit, deliveryDetails);
    }

    private void validateNoDuplicate(
            Integer chainId,
            String brandName,
            String zoneName,
            String service,
            LocalDate deliveryDate,
            Integer excludedEstimateId) {
        estimateRepository.findDuplicate(chainId, brandName, zoneName, service, deliveryDate)
                .ifPresent(existing -> {
                    if (!existing.getEstimatedId().equals(excludedEstimateId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "An estimate with the same chain, brand, zone, service, and delivery date already exists.");
                    }
                });
    }

    private Boolean parseStatusFilter(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ALL" -> null;
            case "ACTIVE" -> Boolean.TRUE;
            case "INACTIVE" -> Boolean.FALSE;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid status filter. Use ALL, ACTIVE, or INACTIVE.");
        };
    }

    private EstimateResponse toResponse(Estimate estimate) {
        Integer chainId = estimate.getChain().getChainId();
        Integer brandId = brandRepository
                .findByBrandNameIgnoreCaseAndChain_ChainId(estimate.getBrandName(), chainId)
                .map(Brand::getBrandId)
                .orElse(null);
        Integer zoneId = brandId == null
                ? null
                : zoneRepository
                        .findByZoneNameIgnoreCaseAndBrand_BrandId(estimate.getZoneName(), brandId)
                        .map(Zone::getZoneId)
                        .orElse(null);
        return EstimateResponse.from(estimate, brandId, zoneId);
    }

    private record HierarchySelection(
            CustomerGroup group,
            CustomerChain chain,
            Brand brand,
            Zone zone) {
    }

    private record ValidatedFields(
            String service,
            BigDecimal costPerUnit,
            String deliveryDetails) {
    }
}
