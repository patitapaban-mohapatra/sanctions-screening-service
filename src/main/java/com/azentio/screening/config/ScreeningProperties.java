package com.azentio.screening.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "screening")
public class ScreeningProperties {
    private Thresholds thresholds = new Thresholds();
    private Explainer explainer = new Explainer();
    private List<String> suffixes = new ArrayList<>(List.of("LTD", "LLP", "PVT", "INC", "GMBH", "PLC"));

    public Thresholds getThresholds() {
        return thresholds;
    }

    public void setThresholds(Thresholds v) {
        thresholds = v;
    }

    public Explainer getExplainer() {
        return explainer;
    }

    public void setExplainer(Explainer v) {
        explainer = v;
    }

    public List<String> getSuffixes() {
        return suffixes;
    }

    public void setSuffixes(List<String> suffixes) {
        this.suffixes = suffixes;
    }

    public static class Thresholds {
        private double block = 0.90, review = 0.70;

        public double getBlock() {
            return block;
        }

        public void setBlock(double v) {
            block = v;
        }

        public double getReview() {
            return review;
        }

        public void setReview(double v) {
            review = v;
        }
    }

    public static class Explainer {
        private boolean enabled = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean v) {
            enabled = v;
        }
    }
}
