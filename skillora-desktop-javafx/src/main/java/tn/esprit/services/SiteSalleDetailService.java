package tn.esprit.services;

import tn.esprit.entities.Reservation;
import tn.esprit.entities.Salle;
import tn.esprit.tools.LocalModelServer;
import tn.esprit.tools.UploadStorage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SiteSalleDetailService {

    private final ReservationService reservationService;

    public SiteSalleDetailService() {
        this.reservationService = new ReservationService();
    }

    public List<Reservation> loadReservationsForSalle(Integer salleId) {
        if (salleId == null) {
            return List.of();
        }

        try {
            List<Reservation> matches = new ArrayList<>();
            for (Reservation reservation : reservationService.getAll()) {
                if (salleId.equals(reservation.getSalleId())) {
                    matches.add(reservation);
                }
            }
            return matches;
        } catch (SQLException exception) {
            return List.of();
        }
    }

    public List<Reservation> loadReservationsForEventSalle(Integer eventId, Integer salleId) {
        if (eventId == null || salleId == null) {
            return List.of();
        }

        try {
            return reservationService.getByEventAndSalle(eventId, salleId);
        } catch (SQLException exception) {
            return List.of();
        }
    }

    public Set<Integer> buildReservedSeatIndexes(Salle salle, List<Reservation> reservations) {
        int capacity = salle == null || salle.getMaxParticipants() == null ? 0 : Math.max(0, salle.getMaxParticipants());
        Set<Integer> reserved = new LinkedHashSet<>();

        for (Reservation reservation : reservations) {
            reserved.addAll(reservationService.extractSeatNumbers(
                    reservation == null ? null : reservation.getNombrePlaces(),
                    capacity
            ));
        }
        return reserved;
    }

    public SeatMatrixSpec buildSeatMatrix(int capacity) {
        int normalizedCapacity = Math.max(0, capacity);
        if (normalizedCapacity == 0) {
            return new SeatMatrixSpec(1, 1, 0);
        }

        int columns = (int) Math.ceil(Math.sqrt(normalizedCapacity));
        int rows = (int) Math.ceil((double) normalizedCapacity / columns);
        return new SeatMatrixSpec(rows, columns, normalizedCapacity);
    }

    public String resolveModelViewerUrl(String modelPath) throws IOException {
        if (modelPath == null || modelPath.isBlank()) {
            return null;
        }

        File file = resolveModelFile(modelPath);
        if (file == null || !file.exists()) {
            return null;
        }

        return LocalModelServer.registerModel(file.toPath());
    }

    public File resolveModelFile(String modelPath) {
        if (modelPath == null || modelPath.isBlank()) {
            return null;
        }

        return resolveFile(modelPath.trim());
    }

    private File resolveFile(String path) {
        if (path.startsWith("/uploads/") || path.startsWith("uploads/")) {
            try {
                return UploadStorage.resolve(path).toFile();
            } catch (RuntimeException ignored) {
                return null;
            }
        }

        File direct = new File(path);
        if (direct.exists()) {
            return direct;
        }

        File fromHome = new File(System.getProperty("user.home"), path);
        if (fromHome.exists()) {
            return fromHome;
        }

        File fromDownloads = new File(new File(System.getProperty("user.home"), "Downloads"), new File(path).getName());
        if (fromDownloads.exists()) {
            return fromDownloads;
        }

        return null;
    }

    public record SeatMatrixSpec(int rows, int columns, int capacity) {
    }
}
