package com.irctc.booking.config;

import com.irctc.booking.entity.Role;
import com.irctc.booking.entity.Train;
import com.irctc.booking.entity.User;
import com.irctc.booking.repository.TrainRepository;
import com.irctc.booking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TrainRepository trainRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, TrainRepository trainRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.trainRepository = trainRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedTrains();
    }

    private void seedAdminUser() {
        if (!userRepository.existsByEmail("admin@irctc.com")) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@irctc.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }

    private void seedTrains() {
        createTrainIfMissing("12301", "Rajdhani Express", "Patna", "Delhi", 100,
                LocalTime.of(10, 0), LocalTime.of(18, 0));
        createTrainIfMissing("12302", "Shatabdi Express", "Delhi", "Patna", 80,
                LocalTime.of(6, 0), LocalTime.of(14, 0));
        createTrainIfMissing("12303", "Duronto Express", "Mumbai", "Bangalore", 120,
                LocalTime.of(22, 0), LocalTime.of(10, 0));
    }

    private void createTrainIfMissing(
            String number, String name, String source, String destination,
            int totalSeats, LocalTime departure, LocalTime arrival) {
        if (!trainRepository.existsByTrainNumber(number)) {
            Train train = new Train();
            train.setTrainNumber(number);
            train.setTrainName(name);
            train.setSource(source);
            train.setDestination(destination);
            train.setTotalSeats(totalSeats);
            train.setDepartureTime(departure);
            train.setArrivalTime(arrival);
            trainRepository.save(train);
        }
    }
}
