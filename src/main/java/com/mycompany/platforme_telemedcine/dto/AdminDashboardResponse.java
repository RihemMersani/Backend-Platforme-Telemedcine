package com.mycompany.platforme_telemedcine.dto;

import java.util.List;

public class AdminDashboardResponse {

    public HeaderBadges headerBadges;
    public List<Kpi> kpis;
    public List<Alert> alerts;
    public List<UpcomingEvent> upcoming;
    public List<Performer> performers;
    public List<String> quickTasks;

    // ===== HEADER =====
    public static class HeaderBadges {
        public int disponibiliteMedecins;
        public double satisfactionPatients;

        public HeaderBadges() {}

        public HeaderBadges(int disponibiliteMedecins, double satisfactionPatients) {
            this.disponibiliteMedecins = disponibiliteMedecins;
            this.satisfactionPatients = satisfactionPatients;
        }
    }

    // ===== KPI =====
    public static class Kpi {
        public String title;
        public String value;
        public String delta;
        public String tone;

        public Kpi() {}

        public Kpi(String title, String value, String delta, String tone) {
            this.title = title;
            this.value = value;
            this.delta = delta;
            this.tone = tone;
        }
    }

    // ===== ALERTS =====
    public static class Alert {
        public String label;
        public int value;

        public Alert() {}

        public Alert(String label, int value) {
            this.label = label;
            this.value = value;
        }
    }

    // ===== AGENDA =====
    public static class UpcomingEvent {
        public String title;
        public String time;
        public String detail;
        public String badge;

        public UpcomingEvent() {}

        public UpcomingEvent(String title, String time, String detail, String badge) {
            this.title = title;
            this.time = time;
            this.detail = detail;
            this.badge = badge;
        }
    }

    // ===== TOP PERFORMERS =====
    public static class Performer {
        public String name;
        public String specialty;
        public int score;

        public Performer() {}

        public Performer(String name, String specialty, int score) {
            this.name = name;
            this.specialty = specialty;
            this.score = score;
        }
    }
}
