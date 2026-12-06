package hu.levente.gt3.application;

import hu.levente.gt3.domain.RaceEntry;
import hu.levente.gt3.domain.Team;
import hu.levente.gt3.domain.Track;
import hu.levente.gt3.factory.TeamFactory;
import hu.levente.gt3.service.RaceSimulator;
import hu.levente.gt3.strategy.DryLapTimeStrategy;
import hu.levente.gt3.strategy.LapTimeStrategy;
import hu.levente.gt3.strategy.WetLapTimeStrategy;
import hu.levente.gt3.factory.TrackFactory;

import java.util.List;
import java.util.Random;

public class RaceApplication {

    public void run() {
        List<Team> teams = TeamFactory.createTeams();
        List<Track> tracks = TrackFactory.createTracks();

        Random random = new Random();

        Track selectedTrack = tracks.get(random.nextInt(tracks.size()));
        int laps = 10;

        boolean wetWeather =
                random.nextDouble() < selectedTrack.getRainProbability();

        LapTimeStrategy strategy = wetWeather
                ? new WetLapTimeStrategy()
                : new DryLapTimeStrategy();

        RaceSimulator simulator = new RaceSimulator(random);

        printRaceInfo(selectedTrack, laps, wetWeather);

        List<RaceEntry> results = simulator.simulate(
                teams,
                selectedTrack,
                laps,
                strategy,
                wetWeather
        );

        printEvents(simulator.getEvents());
        printResults(results);
    }

    private void printRaceInfo(Track track, int laps, boolean wetWeather) {
        System.out.println("=== GT3 Race Simulator ===");
        System.out.println("Palya: " + track.getName());
        System.out.println("Korszam: " + laps);

        System.out.printf(
                "Eso valoszinusege: %.0f%%%n",
                track.getRainProbability() * 100
        );

        System.out.println(
                "Idojaras: " + (wetWeather ? "esos" : "szaraz")
        );
    }

    private void printEvents(List<String> events) {
        System.out.println();
        System.out.println("=== Versenyesemenyek ===");

        if (events.isEmpty()) {
            System.out.println("A futam baleset nelkul zajlott.");
        } else {
            for (String event : events) {
                System.out.println(event);
            }
        }
    }

    private void printResults(List<RaceEntry> results) {
        System.out.println();
        System.out.println("=== Vegeredmeny ===");

        RaceEntry winner = findWinner(results);

        if (winner == null) {
            for (RaceEntry entry : results) {
                System.out.printf(
                        "DNF | %s | %s | Teljesitett korok: %d%n",
                        entry.getTeam().getName(),
                        entry.getTeam().getDriver().getName(),
                        entry.getCompletedLaps()
                );
            }

            System.out.println();
            System.out.println("Minden auto kiesett, nincs gyoztes.");
            return;
        }

        int position = 1;

        for (RaceEntry entry : results) {
            if (entry.isRetired()) {
                System.out.printf(
                        "DNF | %s | %s | Teljesitett korok: %d%n",
                        entry.getTeam().getName(),
                        entry.getTeam().getDriver().getName(),
                        entry.getCompletedLaps()
                );
            } else {
                double gap = entry.getTotalTime() - winner.getTotalTime();

                System.out.printf(
                        "%d. %s | %s | %.3f s | +%.3f s%n",
                        position,
                        entry.getTeam().getName(),
                        entry.getTeam().getDriver().getName(),
                        entry.getTotalTime(),
                        gap
                );

                position++;
            }
        }

        System.out.println();
        System.out.println("Gyoztes: " + winner.getTeam().getName());
    }
    private RaceEntry findWinner(List<RaceEntry> results) {
        for (RaceEntry entry : results) {
            if (!entry.isRetired()) {
                return entry;
            }
        }

        return null;
    }
}