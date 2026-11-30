
package com.libtrack.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        length = 150
    )
    private String name;

    @Column(length = 2000)
    private String biography;

    // Default constructor
    public Author() {
    }

    // Parameterized constructor
    public Author(String name, String biography) {

        this.name = name;

        this.biography = biography;
    }

    // Getter for ID
    public Long getId() {

        return id;
    }

    // Setter for ID
    public void setId(Long id) {

        this.id = id;
    }

    // Getter for name
    public String getName() {

        return name;
    }

    // Setter for name
    public void setName(String name) {

        this.name = name;
    }

    // Getter for biography
    public String getBiography() {

        return biography;
    }

    // Setter for biography
    public void setBiography(String biography) {

        this.biography = biography;
    }
}
