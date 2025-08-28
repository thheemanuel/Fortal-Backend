package com.pvt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.pvt.entity.Company;
import com.pvt.entity.Team;

public interface TeamRepository extends CrudRepository<Team, Integer> {
    Team findByTeamName(String team_name);
    Team findById(int id);
    boolean existsByTeamName(String team_name);
    List<Team> findByTeamNameIsNull();

    @Query("SELECT t FROM Team t WHERE t.id NOT IN (SELECT c.challenger.id FROM Challenge c WHERE c.status = 'ACCEPTED') AND t.id NOT IN (SELECT c.challenged.id FROM Challenge c WHERE c.status = 'ACCEPTED')")
    List<Team> findChallengeableTeams();
    Iterable<Team> findByCompany(Company company);
}