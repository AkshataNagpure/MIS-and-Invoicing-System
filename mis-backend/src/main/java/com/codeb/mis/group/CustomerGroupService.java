package com.codeb.mis.group;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.chain.CustomerChainRepository;

@Service
public class CustomerGroupService {

    private final CustomerGroupRepository repository;
    private final CustomerChainRepository chainRepository;

    public CustomerGroupService(
            CustomerGroupRepository repository,
            CustomerChainRepository chainRepository) {
        this.repository = repository;
        this.chainRepository = chainRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerGroupResponse> listGroups() {
        return repository.findAllByOrderByActiveDescGroupNameAsc().stream()
                .map(CustomerGroupResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerGroupResponse getGroup(Integer groupId) {
        return CustomerGroupResponse.from(findGroup(groupId));
    }

    @Transactional
    public CustomerGroupResponse createGroup(CustomerGroupRequest request) {
        String name = normalizeRequestName(request.groupName());
        validateUniqueName(name, null);
        try {
            return CustomerGroupResponse.from(repository.saveAndFlush(new CustomerGroup(name)));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateNameException();
        }
    }

    @Transactional
    public CustomerGroupResponse updateGroup(Integer groupId, CustomerGroupRequest request) {
        CustomerGroup group = findGroup(groupId);
        String name = normalizeRequestName(request.groupName());
        validateUniqueName(name, groupId);
        group.updateName(name);
        try {
            return CustomerGroupResponse.from(repository.saveAndFlush(group));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateNameException();
        }
    }

    @Transactional
    public CustomerGroupResponse deactivateGroup(Integer groupId) {
        CustomerGroup group = findGroup(groupId);
        if (!group.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This group is already inactive.");
        }
        if (chainRepository.existsByGroup_GroupId(groupId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This group cannot be deactivated because it is associated with one or more chains.");
        }
        group.deactivate();
        return CustomerGroupResponse.from(repository.saveAndFlush(group));
    }

    @Transactional
    public CustomerGroupResponse activateGroup(Integer groupId) {
        CustomerGroup group = findGroup(groupId);
        if (group.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This group is already active.");
        }
        group.activate();
        return CustomerGroupResponse.from(repository.saveAndFlush(group));
    }

    private CustomerGroup findGroup(Integer groupId) {
        return repository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group was not found."));
    }

    private String normalizeRequestName(String groupName) {
        if (groupName == null || groupName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group name is required.");
        }
        String trimmed = groupName.trim();
        if (trimmed.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Group name must not exceed 255 characters.");
        }
        return trimmed;
    }

    private void validateUniqueName(String name, Integer excludedGroupId) {
        repository.findByGroupNameIgnoreCase(name).ifPresent(existing -> {
            if (!existing.getGroupId().equals(excludedGroupId)) {
                throw duplicateNameException();
            }
        });
    }

    private ResponseStatusException duplicateNameException() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Group Already Exists!");
    }
}
