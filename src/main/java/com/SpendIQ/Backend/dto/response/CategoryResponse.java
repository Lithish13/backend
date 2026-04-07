package com.SpendIQ.Backend.dto.response;

public class CategoryResponse {
    private String name;
    private String color;
    private String bg;
    private String icon;

    public CategoryResponse() {}

    public CategoryResponse(String name, String color, String bg, String icon) {
        this.name = name;
        this.color = color;
        this.bg = bg;
        this.icon = icon;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getBg() { return bg; }
    public void setBg(String bg) { this.bg = bg; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
