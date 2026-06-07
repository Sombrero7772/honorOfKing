package com.hok.service;

import com.hok.model.Hero;
import com.hok.model.Player;
import com.hok.model.Searchable;
import com.hok.model.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class SearchService {
    private final GameDataManager dataManager;

    public SearchService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public List<Player> searchPlayers(String keyword) {
        return findMatches(dataManager.getAllPlayers(), keyword);
    }

    public List<Team> searchTeams(String keyword) {
        return findMatches(dataManager.getAllTeams(), keyword);
    }

    public List<Hero> searchHeroes(String keyword) {
        return findMatches(dataManager.getAllHeroes(), keyword);
    }

    private static <T extends Searchable> List<T> findMatches(
            Collection<T> items, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        List<T> matches = new ArrayList<>();
        for (T item : items) {
            if (item.matches(keyword)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}
