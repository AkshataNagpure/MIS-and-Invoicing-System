package com.codeb.mis.zone;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.brand.Brand;
import com.codeb.mis.brand.BrandCompanyOptionResponse;
import com.codeb.mis.brand.BrandRepository;
import com.codeb.mis.chain.ChainGroupOptionResponse;
import com.codeb.mis.chain.CustomerChainRepository;
import com.codeb.mis.group.CustomerGroupRepository;

@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;
    private final BrandRepository brandRepository;
    private final CustomerChainRepository chainRepository;
    private final CustomerGroupRepository groupRepository;

    public ZoneService(
            ZoneRepository zoneRepository,
            BrandRepository brandRepository,
            CustomerChainRepository chainRepository,
            CustomerGroupRepository groupRepository) {
        this.zoneRepository = zoneRepository;
        this.brandRepository = brandRepository;
        this.chainRepository = chainRepository;
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<ZoneResponse> listZones(Integer groupId, Integer chainId, Integer brandId) {
        return zoneRepository.findFiltered(groupId, chainId, brandId).stream()
                .map(ZoneResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ZoneSummaryResponse getSummary() {
        return new ZoneSummaryResponse(
                groupRepository.count(),
                chainRepository.count(),
                brandRepository.count(),
                zoneRepository.count());
    }

    @Transactional(readOnly = true)
    public List<ZoneBrandOptionResponse> listBrandOptions(boolean activeOnly) {
        return brandRepository.findAllByOrderByActiveDescBrandNameAsc().stream()
                .filter(brand -> !activeOnly || brand.isActive())
                .map(ZoneBrandOptionResponse::from)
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
    public List<ChainGroupOptionResponse> listGroupOptions(boolean activeOnly) {
        return groupRepository.findAllByOrderByActiveDescGroupNameAsc().stream()
                .filter(group -> !activeOnly || group.isActive())
                .map(ChainGroupOptionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ZoneResponse getZone(Integer zoneId) {
        return ZoneResponse.from(findZone(zoneId));
    }

    @Transactional
    public ZoneResponse createZone(ZoneRequest request) {
        String zoneName = normalizeZoneName(request.zoneName());
        Brand brand = findBrand(request.brandId());
        if (!brand.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active brands can be selected when adding a zone.");
        }
        validateUniqueZoneName(zoneName, brand.getBrandId(), null);
        try {
            return ZoneResponse.from(zoneRepository.saveAndFlush(new Zone(zoneName, brand)));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateZoneException();
        }
    }

    @Transactional
    public ZoneResponse updateZone(Integer zoneId, ZoneRequest request) {
        Zone zone = findZone(zoneId);
        String zoneName = normalizeZoneName(request.zoneName());
        Brand brand = findBrand(request.brandId());
        boolean brandChanged = !zone.getBrand().getBrandId().equals(brand.getBrandId());
        if (brandChanged && !brand.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active brands can be selected when changing a zone's brand.");
        }
        validateUniqueZoneName(zoneName, brand.getBrandId(), zoneId);
        zone.updateDetails(zoneName, brand);
        try {
            return ZoneResponse.from(zoneRepository.saveAndFlush(zone));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateZoneException();
        }
    }

    @Transactional
    public ZoneResponse deactivateZone(Integer zoneId) {
        Zone zone = findZone(zoneId);
        if (!zone.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This zone is already inactive.");
        }
        zone.deactivate();
        return ZoneResponse.from(zoneRepository.saveAndFlush(zone));
    }

    @Transactional
    public ZoneResponse activateZone(Integer zoneId) {
        Zone zone = findZone(zoneId);
        if (zone.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This zone is already active.");
        }
        zone.activate();
        return ZoneResponse.from(zoneRepository.saveAndFlush(zone));
    }

    private Zone findZone(Integer zoneId) {
        return zoneRepository.findWithHierarchyByZoneId(zoneId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Zone was not found."));
    }

    private Brand findBrand(Integer brandId) {
        if (brandId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand selection is required.");
        }
        return brandRepository.findWithChainAndGroupByBrandId(brandId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected brand was not found."));
    }

    private String normalizeZoneName(String zoneName) {
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Zone name is required.");
        }
        String trimmed = zoneName.trim();
        if (trimmed.length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Zone name must not exceed 50 characters.");
        }
        return trimmed;
    }

    private void validateUniqueZoneName(String zoneName, Integer brandId, Integer excludedZoneId) {
        zoneRepository.findByZoneNameIgnoreCaseAndBrand_BrandId(zoneName, brandId)
                .ifPresent(existing -> {
                    if (!existing.getZoneId().equals(excludedZoneId)) {
                        throw duplicateZoneException();
                    }
                });
    }

    private ResponseStatusException duplicateZoneException() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Zone already exists for the selected brand.");
    }
}
