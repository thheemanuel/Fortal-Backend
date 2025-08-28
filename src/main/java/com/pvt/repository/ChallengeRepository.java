package com.pvt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.pvt.entity.Challenge;
import com.pvt.entity.Team;

public interface ChallengeRepository extends CrudRepository<Challenge, Integer> {
    Challenge findByChallenger(Team team);
    Challenge findById(int id);
    List<Challenge> findByChallenged(Team challenged);
}
