package com.ramesh.library.web;

import com.ramesh.library.model.Member;
import com.ramesh.library.repository.LibraryRepository;
import com.ramesh.library.service.LibraryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Starts the web version of the library system.
 * The same LibraryService used by the console app is wired in as a Spring bean,
 * so the business rules are written once and reused.
 */
@SpringBootApplication
public class LibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }

    @Bean
    LibraryRepository libraryRepository(@Value("${library.data-dir}") String dataDir) {
        return new LibraryRepository(Path.of(dataDir));
    }

    @Bean
    LibraryService libraryService(LibraryRepository repository) {
        return new LibraryService(repository, Clock.systemDefaultZone());
    }

    /** Adds a few sample records the first time the app starts, so the demo is not empty. */
    @Bean
    CommandLineRunner seedSampleData(LibraryService service) {
        return args -> {
            if (!service.allBooks().isEmpty()) {
                return;
            }
            service.addBook("Thirukkural", "Thiruvalluvar");
            service.addBook("Ponniyin Selvan", "Kalki");
            service.addBook("Silappathikaram", "Ilango Adigal");
            service.addBook("Wings of Fire", "A. P. J. Abdul Kalam");
            if (service.allMembers().isEmpty()) {
                Member demo = service.registerMember("Demo Member");
                service.issueBook(2, demo.getId());
            }
        };
    }
}
