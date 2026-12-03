package beng.kung.client.config;

import java.util.ArrayList;
import java.util.List;

public class Category {
    private String name;
    private List<Feature> features = new ArrayList<Feature>();

    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Feature> getFeatures() {
        return features;
    }

    public Category add(Feature feature) {
        features.add(feature);
        return this;
    }
}
