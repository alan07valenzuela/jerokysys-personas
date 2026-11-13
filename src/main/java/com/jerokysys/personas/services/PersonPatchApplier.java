package com.jerokysys.personas.services;

import com.jerokysys.commons.domain.base.Person;
import com.jerokysys.commons.exception.BusinessException;
import com.jerokysys.personas.dto.PersonPatchRequest;

final class PersonPatchApplier {

    private PersonPatchApplier() {
    }

    static void apply(PersonPatchRequest patch, Person person) {
        if (patch.isFirstNamePresent()) {
            if (patch.getFirstName() == null) {
                throw new BusinessException("VALIDATION_ERROR", "firstName cannot be null");
            }
            person.setFirstName(patch.getFirstName());
        }
        if (patch.isLastNamePresent()) {
            if (patch.getLastName() == null) {
                throw new BusinessException("VALIDATION_ERROR", "lastName cannot be null");
            }
            person.setLastName(patch.getLastName());
        }
        if (patch.isPhonePresent()) {
            person.setPhone(patch.getPhone());
        }
        if (patch.isEmailPresent()) {
            person.setEmail(patch.getEmail());
        }
        if (patch.isRucPresent()) {
            person.setRuc(patch.getRuc());
        }
        if (patch.isAddressPresent()) {
            person.setAddress(patch.getAddress());
        }
    }

    static void requireChanges(boolean hasChanges) {
        if (!hasChanges) {
            throw new BusinessException("VALIDATION_ERROR", "PATCH must contain at least one supported field");
        }
    }
}
