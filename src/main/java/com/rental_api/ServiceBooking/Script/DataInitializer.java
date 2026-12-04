package com.rental_api.ServiceBooking.Script;

import com.rental_api.ServiceBooking.Entity.Location;
import com.rental_api.ServiceBooking.Entity.Role;
import com.rental_api.ServiceBooking.Entity.Subject;
import com.rental_api.ServiceBooking.Entity.Tutor;
import com.rental_api.ServiceBooking.Entity.User;
import com.rental_api.ServiceBooking.Repository.LocationRepository;
import com.rental_api.ServiceBooking.Repository.RoleRepository;
import com.rental_api.ServiceBooking.Repository.SubjectRepository;
import com.rental_api.ServiceBooking.Repository.TutorRepository;
import com.rental_api.ServiceBooking.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TutorRepository tutorRepository;
    private final SubjectRepository subjectRepository;
    private final LocationRepository locationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedDefaultTutor();
        seedSubjects();
        seedLocations();
    }

    private void seedRoles() {
        String[] roles = {"admin", "tutor", "student"};
        for (String roleName : roles) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
                System.out.println("✅ Role created: " + roleName);
            }
        }
    }

    private void seedDefaultTutor() {
        String tutorEmail = "tutor@test.com";

        if (userRepository.findByEmail(tutorEmail).isEmpty()) {
            Role tutorRole = roleRepository.findByName("tutor").orElseThrow();

            User tutorUser = User.builder()
                    .fullname("John the Tutor")
                    .username("johntutor")
                    .email(tutorEmail)
                    .password(passwordEncoder.encode("tutor123"))
                    .status(User.Status.ACTIVE)
                    .roles(new HashSet<>(Set.of(tutorRole)))
                    .build();

            userRepository.save(tutorUser);

            Tutor tutorProfile = Tutor.builder()
                    .user(tutorUser)
                    .bio("Hi! I am a professional Mathematics tutor with 10 years experience.")
                    .profilePicture("https://api.dicebear.com/7.x/avataaars/svg?seed=John")
                    .averageRating(5.0)
                    .totalStudentsTaught(0)
                    .build();

            tutorRepository.save(tutorProfile);
            System.out.println("✅ Tutor user and profile seeded: " + tutorEmail);
        }
    }

    private void seedSubjects() {
        List<String> defaultSubjects = List.of(
                "Mathematics",
                "Physics",
                "Chemistry",
                "Biology",
                "English",
                "Khmer Literature",
                "History",
                "Geography",
                "Computer Science",
                "Web Development",
                "Mobile App Development",
                "Graphic Design",
                "UI/UX Design",
                "Chinese",
                "French",
                "Japanese",
                "Korean",
                "Accounting & Finance",
                "Business & Economics",
                "IELTS / TOEFL Preparation"
        );

        Set<String> existingNames = subjectRepository.findAll().stream()
                .map(s -> s.getName().trim().toLowerCase())
                .collect(Collectors.toSet());

        List<Subject> toInsert = new ArrayList<>();
        for (String name : defaultSubjects) {
            if (!existingNames.contains(name.toLowerCase())) {
                toInsert.add(Subject.builder().name(name).build());
            }
        }

        if (!toInsert.isEmpty()) {
            subjectRepository.saveAll(toInsert);
            System.out.println("✅ Seeded " + toInsert.size() + " subjects.");
        }
    }

    private void seedLocations() {
        List<String[]> defaultLocations = List.of(
                new String[]{"Phnom Penh", "Chamkar Mon", "Phnom Penh, Cambodia"},
                new String[]{"Siem Reap", "Siem Reap", "Siem Reap, Cambodia"},
                new String[]{"Battambang", "Battambang", "Battambang, Cambodia"},
                new String[]{"Preah Sihanouk", "Sihanoukville", "Preah Sihanouk, Cambodia"},
                new String[]{"Kampot", "Kampot", "Kampot, Cambodia"},
                new String[]{"Kep", "Kep", "Kep, Cambodia"},
                new String[]{"Kandal", "Ta Khmau", "Kandal, Cambodia"},
                new String[]{"Kampong Cham", "Kampong Cham", "Kampong Cham, Cambodia"},
                new String[]{"Kampong Chhnang", "Kampong Chhnang", "Kampong Chhnang, Cambodia"},
                new String[]{"Kampong Speu", "Chbar Mon", "Kampong Speu, Cambodia"},
                new String[]{"Kampong Thom", "Stueng Saen", "Kampong Thom, Cambodia"},
                new String[]{"Takeo", "Doun Kaev", "Takeo, Cambodia"},
                new String[]{"Prey Veng", "Prey Veng", "Prey Veng, Cambodia"},
                new String[]{"Svay Rieng", "Svay Rieng", "Svay Rieng, Cambodia"},
                new String[]{"Banteay Meanchey", "Serei Saophoan", "Banteay Meanchey, Cambodia"},
                new String[]{"Pursat", "Pursat", "Pursat, Cambodia"},
                new String[]{"Pailin", "Pailin", "Pailin, Cambodia"},
                new String[]{"Koh Kong", "Khemarak Phoumin", "Koh Kong, Cambodia"},
                new String[]{"Kratie", "Kratie", "Kratie, Cambodia"},
                new String[]{"Stung Treng", "Stung Treng", "Stung Treng, Cambodia"},
                new String[]{"Ratanakiri", "Banlung", "Ratanakiri, Cambodia"},
                new String[]{"Mondulkiri", "Sen Monorom", "Mondulkiri, Cambodia"},
                new String[]{"Preah Vihear", "Preah Vihear", "Preah Vihear, Cambodia"},
                new String[]{"Oddar Meanchey", "Samraong", "Oddar Meanchey, Cambodia"},
                new String[]{"Tboung Khmum", "Suong", "Tboung Khmum, Cambodia"}
        );

        Set<String> existingKeys = locationRepository.findAll().stream()
                .map(l -> ((l.getCity() != null ? l.getCity().trim().toLowerCase() : "") + "|"
                        + (l.getDistrict() != null ? l.getDistrict().trim().toLowerCase() : "")))
                .collect(Collectors.toSet());

        List<Location> toInsert = new ArrayList<>();
        for (String[] loc : defaultLocations) {
            String key = loc[0].toLowerCase() + "|" + loc[1].toLowerCase();
            if (!existingKeys.contains(key)) {
                toInsert.add(Location.builder()
                        .city(loc[0])
                        .district(loc[1])
                        .address(loc[2])
                        .build());
            }
        }

        if (!toInsert.isEmpty()) {
            locationRepository.saveAll(toInsert);
            System.out.println("✅ Seeded " + toInsert.size() + " locations.");
        }
    }
}
