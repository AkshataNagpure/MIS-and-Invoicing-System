package com.codeb.mis.group;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerGroupService {

    private final CustomerGroupRepository repository;

    public CustomerGroupService(CustomerGroupRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CustomerGroupResponse> listGroups() {
        return repository.findAllByOrderByActiveDescGroupNameAsc().stream()
                .map(CustomerGroupResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerGroupResponse getGroup(Long groupId) {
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
    public CustomerGroupResponse updateGroup(Long groupId, CustomerGroupRequest request) {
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
    public CustomerGroupResponse deactivateGroup(Long groupId) {
        CustomerGroup group = findGroup(groupId);
        if (!group.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This group is already inactive.");
        }
        group.deactivate();
        return CustomerGroupResponse.from(repository.saveAndFlush(group));
    }

    private CustomerGroup findGroup(Long groupId) {
        return repository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group was not found."));
    }

    private String normalizeRequestName(String groupName) {
        if (groupName == null || groupName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Group name is required.");
        }
        return groupName.trim();
    }

    private void validateUniqueName(String name, Long excludedGroupId) {
        String normalizedName = name.toLowerCase(Locale.ROOT);
        repository.findByNormalizedName(normalizedName).ifPresent(existing -> {
            if (!existing.getGroupId().equals(excludedGroupId)) {
                throw duplicateNameException();
            }
        });
    }

    private ResponseStatusException duplicateNameException() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Group name already exists. Please enter a different group name.");
    }
}
