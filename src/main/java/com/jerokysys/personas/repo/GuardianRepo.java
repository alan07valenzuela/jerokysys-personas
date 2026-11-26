package com.jerokysys.personas.repo;

import java.util.List;

import com.jerokysys.commons.domain.entity.Guardian;
import com.jerokysys.commons.repository.BaseRepository;

public interface GuardianRepo extends BaseRepository<Guardian, Long> {

    List<Guardian> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRucContainingIgnoreCase(
            String firstName, String lastName, String ruc);
}
