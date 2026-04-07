package com.SpendIQ.Backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String color;

    @Column
    private String bg;

    @Column
    private String icon;

    public Category() {}

    public Category(String name, String color, String bg, String icon) {
        this.name = name;
        this.color = color;
        this.bg = bg;
        this.icon = icon;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getBg() { return bg; }
    public void setBg(String bg) { this.bg = bg; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
