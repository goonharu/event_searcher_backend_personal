package com.example.ssc.stage;


import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.model.User;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("api/stage")
@CrossOrigin(origins = "*")
public class StagesController {

    private final StagesRepository stagesRepository;
    private final EventRepository eventRepository;

    public StagesController(StagesRepository stagesRepository, EventRepository eventRepository) {
        this.stagesRepository = stagesRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping("/stages")
    public List<Stages> getAll() {
        return stagesRepository.findAll();
    }

    @GetMapping("/layoutByStadiumId")
    public ResponseEntity<?> getByStadiumId(@RequestParam Long stadiumId) throws IOException {
        Stages stage = stagesRepository.findById(stadiumId).get();

        if (stage == null) {
            return ResponseEntity.badRequest().body("No stadium with id " + stadiumId);
        }

        String path = "Stadiums/" + stage.getFileName() + ".json";
        ClassPathResource classPathResource = new ClassPathResource(path);

        System.out.println(path);

        if (!classPathResource.exists()) {
            return ResponseEntity.status(500).body("Layout File Not Found");
        }

        String json = new String(classPathResource.getInputStream().readAllBytes());
        return ResponseEntity.ok(json);
    }

    @GetMapping("/layout")
    public ResponseEntity<?> getLayout(@RequestParam Long eventId) throws IOException {
        Event event = eventRepository.findById(eventId).orElse(null);

        if (event == null) {
            return ResponseEntity.badRequest().body("Invalid Event ID");
        }

        Stages stages = stagesRepository.findById(event.getStage().getId()).orElse(null);

        if (stages == null) {
            return ResponseEntity.badRequest().body("No stage found for event ID: " + eventId);
        }

        String path = "Stadiums/" + stages.getFileName() + ".json";
        ClassPathResource classPathResource = new ClassPathResource(path);

        System.out.println(path);

        if (!classPathResource.exists()) {
            return ResponseEntity.status(500).body("Layout File Not Found");
        }

        String json = new String(classPathResource.getInputStream().readAllBytes());
//        System.out.println(json);

        return ResponseEntity.ok().body(json);
    }
}
