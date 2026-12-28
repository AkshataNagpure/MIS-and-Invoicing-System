package com.codeb.mis.chain;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.brand.BrandRepository;
import com.codeb.mis.group.CustomerGroup;
import com.codeb.mis.group.CustomerGroupRepository;

@Service
public class CustomerChainService {

    private static final Pattern GSTIN_PATTERN =
            Pattern.compile("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$");

    private final CustomerChainRepository chainRepository;
    private final CustomerGroupRepository groupRepository;
    private final BrandRepository brandRepository;

    public CustomerChainService(
            CustomerChainRepository chainRepository,
            CustomerGroupRepository groupRepository,
            BrandRepository brandRepository) {
        this.chainRepository = chainRepository;
        this.groupRepository = groupRepository;
        this.brandRepository = brandRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerChainResponse> listChains(Integer groupId) {
        List<CustomerChain> chains = groupId == null
                ? chainRepository.findAllByOrderByActiveDescCompanyNameAsc()
                : chainRepository.findByGroup_GroupIdOrderByActiveDescCompanyNameAsc(groupId);
        return chains.stream().map(CustomerChainResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ChainSummaryResponse getSummary() {
        return new ChainSummaryResponse(groupRepository.count(), chainRepository.count());
    }

    @Transactional(readOnly = true)
    public List<ChainGroupOptionResponse> listGroupOptions(boolean activeOnly) {
        return groupRepository.findAllByOrderByActiveDescGroupNameAsc().stream()
                .filter(group -> !activeOnly || group.isActive())
                .map(ChainGroupOptionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerChainResponse getChain(Integer chainId) {
        return CustomerChainResponse.from(findChain(chainId));
    }

    @Transactional
    public CustomerChainResponse createChain(CustomerChainRequest request) {
        String companyName = normalizeCompanyName(request.companyName());
        String gstnNo = normalizeAndValidateGstn(request.gstnNo());
        CustomerGroup group = findGroup(request.groupId());
        if (!group.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active groups can be selected when adding a company.");
        }
        validateUniqueGstn(gstnNo, null);
        try {
            return CustomerChainResponse.from(
                    chainRepository.saveAndFlush(new CustomerChain(companyName, gstnNo, group)));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateGstnException();
        }
    }

    @Transactional
    public CustomerChainResponse updateChain(Integer chainId, CustomerChainRequest request) {
        CustomerChain chain = findChain(chainId);
        String companyName = normalizeCompanyName(request.companyName());
        String gstnNo = normalizeAndValidateGstn(request.gstnNo());
        CustomerGroup group = findGroup(request.groupId());
        boolean groupChanged = !chain.getGroup().getGroupId().equals(group.getGroupId());
        if (groupChanged && !group.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active groups can be selected when changing a company's group.");
        }
        validateUniqueGstn(gstnNo, chainId);
        chain.updateDetails(companyName, gstnNo, group);
        try {
            return CustomerChainResponse.from(chainRepository.saveAndFlush(chain));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateGstnException();
        }
    }

    @Transactional
    public CustomerChainResponse deactivateChain(Integer chainId) {
        CustomerChain chain = findChain(chainId);
        if (!chain.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This company is already inactive.");
        }
        if (brandRepository.existsByChain_ChainId(chainId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This company cannot be deactivated because it is associated with one or more brands.");
        }
        chain.deactivate();
        return CustomerChainResponse.from(chainRepository.saveAndFlush(chain));
    }

    @Transactional
    public CustomerChainResponse activateChain(Integer chainId) {
        CustomerChain chain = findChain(chainId);
        if (chain.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This company is already active.");
        }
        chain.activate();
        return CustomerChainResponse.from(chainRepository.saveAndFlush(chain));
    }

    private CustomerChain findChain(Integer chainId) {
        return chainRepository.findWithGroupByChainId(chainId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company was not found."));
    }

    private CustomerGroup findGroup(Integer groupId) {
        if (groupId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group selection is required.");
        }
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Selected group was not found."));
    }

    private String normalizeCompanyName(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Company name is required.");
        }
        String trimmed = companyName.trim();
        if (trimmed.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Company name must not exceed 255 characters.");
        }
        return trimmed;
    }

    private String normalizeAndValidateGstn(String gstnNo) {
        if (gstnNo == null || gstnNo.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "GSTN number is required.");
        }
        String normalized = gstnNo.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != 15 || !GSTIN_PATTERN.matcher(normalized).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid 15-character GSTN number (e.g., 27AABCU9603R1ZM).");
        }
        return normalized;
    }

    private void validateUniqueGstn(String gstnNo, Integer excludedChainId) {
        chainRepository.findByGstnNoIgnoreCase(gstnNo).ifPresent(existing -> {
            if (!existing.getChainId().equals(excludedChainId)) {
                throw duplicateGstnException();
            }
        });
    }

    private ResponseStatusException duplicateGstnException() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "GSTN number already exists. Please enter a unique GSTN number.");
    }
}
