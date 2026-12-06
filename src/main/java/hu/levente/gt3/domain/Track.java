package hu.levente.gt3.domain;

public class Track {

    private final String name;
    private final double baseLapTime;
    private final double rainProbability;

    public Track(String name, double baseLapTime, double rainProbability) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "A palya neve nem lehet ures."
            );
        }

        if (!Double.isFinite(baseLapTime) || baseLapTime <= 0) {
            throw new IllegalArgumentException(
                    "Az alap-koridonek pozitiv, veges szamnak kell lennie."
            );
        }

        if (!Double.isFinite(rainProbability)
                || rainProbability < 0
                || rainProbability > 1) {
            throw new IllegalArgumentException(
                    "Az eso valoszinusegenek 0 es 1 kozott kell lennie."
            );
        }

        this.name = name.strip();
        this.baseLapTime = baseLapTime;
        this.rainProbability = rainProbability;
    }

    public String getName() {
        return name;
    }

    public double getBaseLapTime() {
        return baseLapTime;
    }

    public double getRainProbability() {
        return rainProbability;
    }
}