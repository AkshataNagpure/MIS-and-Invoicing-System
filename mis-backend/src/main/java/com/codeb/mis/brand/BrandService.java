package com.codeb.mis.brand;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.chain.ChainGroupOptionResponse;
import com.codeb.mis.chain.CustomerChain;
import com.codeb.mis.chain.CustomerChainRepository;
import com.codeb.mis.group.CustomerGroupRepository;
import com.codeb.mis.zone.ZoneRepository;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final CustomerChainRepository chainRepository;
    private final CustomerGroupRepository groupRepository;
    private final ZoneRepository zoneRepository;

    public BrandService(
            BrandRepository brandRepository,
            CustomerChainRepository chainRepository,
            CustomerGroupRepository groupRepository,
            ZoneRepository zoneRepository) {
        this.brandRepository = brandRepository;
        this.chainRepository = chainRepository;
        this.groupRepository = groupRepository;
        this.zoneRepository = zoneRepository;
    }

    @Transactional(readOnly = true)
    public List<BrandResponse> listBrands(Integer chainId, Integer groupId) {
        List<Brand> brands;
        if (chainId != null && groupId != null) {
            brands = brandRepository
                    .findByChain_ChainIdAndChain_Group_GroupIdOrderByActiveDescBrandNameAsc(chainId, groupId);
        } else if (chainId != null) {
            brands = brandRepository.findByChain_ChainIdOrderByActiveDescBrandNameAsc(chainId);
        } else if (groupId != null) {
            brands = brandRepository.findByChain_Group_GroupIdOrderByActiveDescBrandNameAsc(groupId);
        } else {
            brands = brandRepository.findAllByOrderByActiveDescBrandNameAsc();
        }
        return brands.stream().map(BrandResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BrandSummaryResponse getSummary() {
        return new BrandSummaryResponse(
                groupRepository.count(),
                chainRepository.count(),
                brandRepository.count());
    }

    @Transactional(readOnly = true)
    public List<BrandCompanyOptionResponse> listCompanyOptions(boolean activeOnly) {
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
    public BrandResponse getBrand(Integer brandId) {
        return BrandResponse.from(findBrand(brandId));
    }

    @Transactional
    public BrandResponse createBrand(BrandRequest request) {
        String brandName = normalizeBrandName(request.brandName());
        CustomerChain chain = findChain(request.chainId());
        if (!chain.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active companies can be selected when adding a brand.");
        }
        validateUniqueBrandName(brandName, chain.getChainId(), null);
        try {
            return BrandResponse.from(
                    brandRepository.saveAndFlush(new Brand(brandName, chain)));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateBrandException();
        }
    }

    @Transactional
    public BrandResponse updateBrand(Integer brandId, BrandRequest request) {
        Brand brand = findBrand(brandId);
        String brandName = normalizeBrandName(request.brandName());
        CustomerChain chain = findChain(request.chainId());
        boolean chainChanged = !brand.getChain().getChainId().equals(chain.getChainId());
        if (chainChanged && !chain.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active companies can be selected when changing a brand's company.");
        }
        validateUniqueBrandName(brandName, chain.getChainId(), brandId);
        brand.updateDetails(brandName, chain);
        try {
            return BrandResponse.from(brandRepository.saveAndFlush(brand));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateBrandException();
        }
    }

    @Transactional
    public BrandResponse deactivateBrand(Integer brandId) {
        Brand brand = findBrand(brandId);
        if (!brand.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This brand is already inactive.");
        }
        if (zoneRepository.existsByBrand_BrandId(brandId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This brand cannot be deactivated because it is associated with one or more zones.");
        }
        brand.deactivate();
        return BrandResponse.from(brandRepository.saveAndFlush(brand));
    }

    @Transactional
    public BrandResponse activateBrand(Integer brandId) {
        Brand brand = findBrand(brandId);
        if (brand.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This brand is already active.");
        }
        brand.activate();
        return BrandResponse.from(brandRepository.saveAndFlush(brand));
    }

    private Brand findBrand(Integer brandId) {
        return brandRepository.findWithChainAndGroupByBrandId(brandId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Brand was not found."));
    }

    private CustomerChain findChain(Integer chainId) {
        if (chainId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Company selection is required.");
        }
        return chainRepository.findWithGroupByChainId(chainId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected company was not found."));
    }

    private String normalizeBrandName(String brandName) {
        if (brandName == null || brandName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand name is required.");
        }
        String trimmed = brandName.trim();
        if (trimmed.length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Brand name must not exceed 50 characters.");
        }
        return trimmed;
    }

    private void validateUniqueBrandName(String brandName, Integer chainId, Integer excludedBrandId) {
        brandRepository.findByBrandNameIgnoreCaseAndChain_ChainId(brandName, chainId)
                .ifPresent(existing -> {
                    if (!existing.getBrandId().equals(excludedBrandId)) {
                        throw duplicateBrandException();
                    }
                });
    }

    private ResponseStatusException duplicateBrandException() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Brand already exists for the selected company.");
    }
}
