package com.chsbk.boilers_web.configs;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Data
@Validated
@ConfigurationProperties(prefix = "boilers.testgen")
public class TestGenProperties {

    private Long periodMs = 3000L;

    private Back lastValueChangedBackMs = new Back();

    private IsOk isOk = new IsOk();

    private Range tUlica = new Range(14.0, 24.0, 2);
    private TPod tPod = new TPod();
    private PPod pPod = new PPod();
    private TPlan tPlan = new TPlan();
    private Range tAlarm = new Range(34.5, 53.5, 5);

    private List<String> pPodLowFixed;
    private List<String> pPodHighFixed;

    @Data
    public static class Back {
        private long min = 10_000;
        private long max = 30_000;
    }

    @Data
    public static class IsOk {
        private int prob2 = 70; // %
    }

    @Data
    public static class Range {
        private double min;
        private double max;
        private int scale;
        public Range() {}
        public Range(double min, double max, int scale) {
            this.min = min; this.max = max; this.scale = scale;
        }
    }

    @Data
    public static class TPod extends Range {
        private int zeroProb = 15; // %
        public TPod() { super(13.0, 50.0, 2); }
    }

    @Data
    public static class PPod extends Range {
        private int zeroProb = 20; // %
        private Anomaly anomaly = new Anomaly();
        public PPod() { super(0.05, 0.5, 2); }
        @Data
        public static class Anomaly extends Range {
            private boolean enabled = true;
            private int id = 5;
            public Anomaly() { super(90.0, 100.0, 1); }
        }
    }

    @Data
    public static class TPlan extends Range {
        private int zeroProb = 10;       // %
        private int followTPodProb = 60; // %
        public TPlan() { super(40.0, 55.0, 0); }
    }
}
