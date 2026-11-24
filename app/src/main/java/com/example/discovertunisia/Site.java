package com.example.discovertunisia;

public class Site {
    private int id;
    private String name;
    private String governorate;
    private String category;
    private String description;
    private String imageName;
    private double latitude;
    private double longitude;

    public Site(int id, String name, String governorate, String category,
                String description, String imageName,
                double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.governorate = governorate;
        this.category = category;
        this.description = description;
        this.imageName = imageName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGovernorate() { return governorate; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImageName() { return imageName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}