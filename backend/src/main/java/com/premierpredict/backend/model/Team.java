package com.premierpredict.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "teams")
public class Team {

    @Id
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "short_name", length = 100)
    private String shortName;

    @Column(length = 10)
    private String tla;

    @Column(name = "crest_url", length = 500)
    private String crestUrl;

    public Team() {
    }

    public Team(Long id, String name, String shortName,
                String tla, String crestUrl) {
        this.id = id;
        this.name = name;
        this.shortName = shortName;
        this.tla = tla;
        this.crestUrl = crestUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public String getTla() {
        return tla;
    }

    public String getCrestUrl() {
        return crestUrl;
    }
}