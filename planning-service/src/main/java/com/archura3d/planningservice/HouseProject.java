package com.archura3d.planningservice;

import jakarta.persistence.*;

@Entity
@Table(name = "house_projects")
public class HouseProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false)
    private String name;

    @Column(name = "plot_width", nullable = false)
    private Double plotWidth;

    @Column(name = "plot_length", nullable = false)
    private Double plotLength;

    @Column(name = "target_budget")
    private Double targetBudget;

    @Lob
    @Column(name = "layout_json", columnDefinition = "TEXT", nullable = false)
    private String layoutJson;

    @Column(name = "wall_material")
    private String wallMaterial;

    @Column(name = "roof_material")
    private String roofMaterial;

    @Column(name = "foundation_material")
    private String foundationMaterial;

    public HouseProject() {}

    public HouseProject(String userId, String name, Double plotWidth, Double plotLength, Double targetBudget, String layoutJson) {
        this.userId = userId;
        this.name = name;
        this.plotWidth = plotWidth;
        this.plotLength = plotLength;
        this.targetBudget = targetBudget;
        this.layoutJson = layoutJson;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPlotWidth() { return plotWidth; }
    public void setPlotWidth(Double plotWidth) { this.plotWidth = plotWidth; }

    public Double getPlotLength() { return plotLength; }
    public void setPlotLength(Double plotLength) { this.plotLength = plotLength; }

    public Double getTargetBudget() { return targetBudget; }
    public void setTargetBudget(Double targetBudget) { this.targetBudget = targetBudget; }

    public String getLayoutJson() { return layoutJson; }
    public void setLayoutJson(String layoutJson) { this.layoutJson = layoutJson; }

    public String getWallMaterial() { return wallMaterial; }
    public void setWallMaterial(String wallMaterial) { this.wallMaterial = wallMaterial; }

    public String getRoofMaterial() { return roofMaterial; }
    public void setRoofMaterial(String roofMaterial) { this.roofMaterial = roofMaterial; }

    public String getFoundationMaterial() { return foundationMaterial; }
    public void setFoundationMaterial(String foundationMaterial) { this.foundationMaterial = foundationMaterial; }
}
