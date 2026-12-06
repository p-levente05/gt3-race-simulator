package hu.levente.gt3.factory;

import hu.levente.gt3.domain.Track;

import java.util.List;

public final class TrackFactory {

    private TrackFactory() {
    }

    public static List<Track> createTracks() {
        return List.of(
                new Track("Monza", 110.0, 0.20),
                new Track("Spa-Francorchamps", 140.0, 0.40),
                new Track("Hungaroring", 105.0, 0.15)
        );
    }
}