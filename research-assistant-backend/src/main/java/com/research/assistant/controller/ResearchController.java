package com.research.assistant.controller;

import com.research.assistant.entity.ResearchRequest;
import com.research.assistant.service.ResearchService;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/research")
@RestController
@CrossOrigin(origins = "*")
public class ResearchController {

    private final ResearchService service;

    public ResearchController(ResearchService service) {
        this.service = service;
    }

    @PostMapping("/process")
    public ResponseEntity<String> processContent(@RequestBody ResearchRequest request) {
        String result = service.processContent(request);
        return ResponseEntity.ok(result);
    }
}
